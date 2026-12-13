Import-Module (Join-Path $PSScriptRoot 'InfrastructureWorkspaces.psm1')
function Resolve-AtfJ5MavenRepository {
    param([string]$Repository = '')
    if (-not [string]::IsNullOrWhiteSpace($Repository)) {
        $configured = [IO.Path]::GetFullPath($Repository)
        $boundary=Get-AtfInfrastructurePath -Area cache
        if(-not$configured.StartsWith($boundary+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)){throw 'Configured build repository must be inside the registered infrastructure/cache root.'}
        Assert-AtfPhysicalPath -Path $configured
        if (-not (Test-Path -LiteralPath $configured -PathType Container)) { throw "Configured Maven repository does not exist: $configured" }
        return $configured
    }
    $cache = Join-Path (Get-AtfInfrastructurePath -Area cache) 'maven'
    $ready = Join-Path $cache '.atf-j5-cache-ready'
    if (Test-Path -LiteralPath $ready -PathType Leaf) { return $cache }
    if (Test-Path -LiteralPath $cache) { throw "Incomplete managed Maven cache found at $cache. Preserve it for inspection or choose -MavenRepository explicitly." }
    $profile = [Environment]::GetFolderPath([Environment+SpecialFolder]::UserProfile)
    $seed = Join-Path $profile '.m2\repository'
    if (-not (Test-Path -LiteralPath $seed -PathType Container)) { throw "Seed Maven repository is missing: $seed" }
    New-Item -ItemType Directory -Path $cache | Out-Null
    & robocopy $seed $cache /E /XD .locks /R:1 /W:1 /NFL /NDL /NJH /NJS /NP | Out-Null
    if ($LASTEXITCODE -ge 8) { throw "Could not seed managed Maven cache from $seed; inspect $cache before retrying." }
    [IO.File]::WriteAllText($ready,('Seeded from ' + $seed + [Environment]::NewLine),[Text.UTF8Encoding]::new($false))
    return $cache
}
function Enter-AtfJ5CacheLease {
    param([Parameter(Mandatory)][string]$Repository)
    $folder=[IO.Path]::GetFullPath($Repository)
    if(-not(Test-Path -LiteralPath $folder -PathType Container)){throw 'Cache repository is unavailable.'}
    $path=Join-Path $folder '.atf-j5-runtime.lock'
    Assert-AtfPhysicalPath -Path $path
    try {return [IO.File]::Open($path,[IO.FileMode]::OpenOrCreate,[IO.FileAccess]::ReadWrite,[IO.FileShare]::None)}
    catch [IO.IOException] {throw "Maven cache is in use by another component or arena run: $folder"}
}

function Get-AtfJ5LeasedRepository {
    param([Parameter(Mandatory)][IO.FileStream]$Lease)

    if (!$Lease.CanWrite -or [IO.Path]::GetFileName($Lease.Name) -cne '.atf-j5-runtime.lock') {
        throw 'A held Maven cache reservation is required.'
    }
    $folder = [IO.Path]::GetDirectoryName($Lease.Name)
    Assert-AtfPhysicalPath -Path $folder
    return $folder
}

function Get-AtfJ5CacheFileHash([string]$Path) {
    Assert-AtfPhysicalPath -Path $Path
    if (Test-Path -LiteralPath $Path -PathType Leaf) {
        return (Get-FileHash -LiteralPath $Path).Hash.ToLowerInvariant()
    }
    return $null
}

function Get-AtfJ5MavenBootstrap {
    param([Parameter(Mandatory)][string]$ProjectRoot, [Parameter(Mandatory)][IO.FileStream]$Lease)

    $repository = Get-AtfJ5LeasedRepository -Lease $Lease
    $pomPath = Join-Path $ProjectRoot 'pom.xml'
    Assert-AtfPhysicalPath -Path $pomPath
    $pom = [xml][IO.File]::ReadAllText($pomPath)
    $arguments = [Collections.Generic.List[string]]::new()
    $coordinates = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    $libraries = @(foreach ($profile in $pom.project.profiles.profile) {
        $id = [string]$profile.id
        if ($id -cnotmatch '^bootstrap-[a-z]+(?:-[a-z]+)*$') { continue }
        $flag = "rentz.maven.reuse.$id"
        $plugins = @($profile.build.plugins.plugin | Where-Object artifactId -CEQ 'maven-install-plugin')
        if ($plugins.Count -ne 1 -or $profile.activation.property.name -cne "!$flag") {
            throw "Invalid Maven cache bootstrap profile $id."
        }
        $execution = @($plugins[0].executions.execution)
        if ($execution.Count -ne 1 -or $execution[0].id -cne $id -or $execution[0].goals.goal -cne 'install-file') {
            throw "Unexpected Maven install execution in $id."
        }
        $config = $execution[0].configuration
        $pattern = '^\$\{maven\.multiModuleProjectDirectory\}/lib/(?<artifact>[a-z0-9-]+)-\$\{(?<version>[a-z0-9.-]+)\}\.jar$'
        $match = [regex]::Match($config.file,$pattern)
        if (!$match.Success -or $config.pomFile -cne [IO.Path]::ChangeExtension($config.file,'pom')) {
            throw "Expected a paired Maven JAR and POM in $id."
        }
        $artifact = $match.Groups['artifact'].Value
        $versionProperty = $match.Groups['version'].Value
        $version = [string]$pom.project.properties.$versionProperty
        if ($version -cnotmatch '^[A-Za-z0-9][A-Za-z0-9.-]*$' -or $version.Contains('..')) {
            throw "Invalid pinned Maven version in $id."
        }
        $stem = "$artifact-$version"
        $sourcePom = Join-Path $ProjectRoot "lib/$stem.pom"
        Assert-AtfPhysicalPath -Path $sourcePom
        $publisher = ([xml][IO.File]::ReadAllText($sourcePom)).project
        $group = [string]$publisher.groupId
        $coordinate = "$($group):$($artifact):$version"
        if ($group -cnotmatch '^[a-zA-Z0-9]+(?:\.[a-zA-Z0-9]+)*$' -or
                $publisher.artifactId -cne $artifact -or $publisher.version -cne $version -or !$coordinates.Add($coordinate)) {
            throw "The paired Maven POM has an unexpected or duplicate coordinate in $id."
        }

        $relative = "$($group.Replace('.','/'))/$artifact/$version"
        $directory = Join-Path $repository $relative
        $markerPath = Join-Path $directory '_remote.repositories'
        Assert-AtfPhysicalPath -Path $markerPath
        $marker = if (Test-Path -LiteralPath $markerPath -PathType Leaf) { [IO.File]::ReadAllLines($markerPath) } else { @() }
        $files = @(foreach ($extension in 'jar','pom') {
            $name = "$stem.$extension"
            $expected = Get-AtfJ5CacheFileHash (Join-Path $ProjectRoot "lib/$name")
            if (!$expected) { throw "Missing pinned Maven input $name." }
            [ordered]@{
                path="$relative/$name"; sha256=$expected
                beforeSha256=(Get-AtfJ5CacheFileHash (Join-Path $directory $name))
                locallyInstalled=(("$name>=") -cin $marker)
            }
        })
        $reuse = !@($files | Where-Object { !$_.locallyInstalled -or $_.beforeSha256 -cne $_.sha256 }).Count
        if ($reuse) { $arguments.Add("-D$flag=true") }
        [ordered]@{profile=$id; coordinate=$coordinate; decision=$(if($reuse){'reuse'}else{'install'}); files=$files}
    })
    return [ordered]@{repository=$repository; arguments=$arguments.ToArray(); libraries=$libraries}
}

function Complete-AtfJ5MavenBootstrap {
    param($Plan, [Parameter(Mandatory)][IO.FileStream]$Lease, [int]$ExitCode, [string]$Receipt)

    $repository = Get-AtfJ5LeasedRepository -Lease $Lease
    if ($repository -cne $Plan.repository) { throw 'The Maven cache reservation differs from the bootstrap plan.' }
    $mismatch = @(
        foreach ($library in $Plan.libraries) {
            foreach ($file in $library.files) {
                $file.afterSha256 = Get-AtfJ5CacheFileHash (Join-Path $repository $file.path)
                if ($file.afterSha256 -cne $file.sha256) { $file.path }
            }
        }
    )
    $status = if ($ExitCode) { 'MAVEN_FAILED' } elseif ($mismatch.Count) { 'CACHE_MISMATCH' } elseif (!$Plan.libraries.Count) { 'LEGACY_INSTALL' } else { 'VERIFIED' }
    [ordered]@{
        schemaVersion=1; kind='maven-local-libraries'; status=$status; repository=$repository
        mavenExitCode=$ExitCode; libraries=$Plan.libraries; mismatches=$mismatch
    } | ConvertTo-Json -Depth 7 | Set-Content -LiteralPath $Receipt -Encoding utf8NoBOM
    return $status
}

Export-ModuleMember -Function Resolve-AtfJ5MavenRepository,Enter-AtfJ5CacheLease,Get-AtfJ5MavenBootstrap,Complete-AtfJ5MavenBootstrap
