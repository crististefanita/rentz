Import-Module (Join-Path $PSScriptRoot '../../scripts/InfrastructureWorkspaces.psm1')

function Read-RentzExecutionArchive {
    param([string]$Path, [string]$SourceCommit, [int]$MavenTests, [int]$AndroidJvmTests)

    Assert-AtfPhysicalPath -Path $Path
    $archive = [IO.Compression.ZipFile]::OpenRead($Path)
    try {
        $manifestEntry = $archive.GetEntry('inventory.json')
        if (!$manifestEntry) { throw 'The execution ZIP has no inventory.' }
        $reader = [IO.StreamReader]::new($manifestEntry.Open())
        try { $inventory = $reader.ReadToEnd() | ConvertFrom-Json -AsHashtable }
        finally { $reader.Dispose() }
        if ($inventory.schemaVersion -ne 1 -or $inventory.status -cne 'PASS' -or
                $inventory.sourceCommit -cne $SourceCommit -or $inventory.mavenTests -ne $MavenTests -or
                $inventory.androidJvmTests -ne $AndroidJvmTests -or
                $archive.Entries.Count -ne ($inventory.files.Count + 1)) {
            throw 'The execution inventory differs from the qualified source or test totals.'
        }

        $paths = [Collections.Generic.HashSet[string]]::new([StringComparer]::OrdinalIgnoreCase)
        $settings = [Xml.XmlReaderSettings]::new()
        $settings.DtdProcessing = [Xml.DtdProcessing]::Prohibit
        $settings.XmlResolver = $null
        $xmlCount = 0
        $testCounts = @{ maven = 0; 'android-jvm' = 0 }
        foreach ($row in $inventory.files) {
            if ($row.path -cnotmatch '^(?:junit/(?:maven/(?:atf-tests|game-core)|android-jvm)/TEST-[\w.$-]+\.xml|(?:logs|receipts)/[\w-]+\.(?:log|json))$' -or
                    !$paths.Add($row.path) -or $row.bytes -le 0 -or $row.sha256 -cnotmatch '^[a-f0-9]{64}$') {
                throw 'Invalid or duplicate member in the execution inventory.'
            }
            $entry = $archive.GetEntry($row.path)
            if (!$entry -or $entry.Length -ne $row.bytes) { throw "Execution ZIP member differs: $($row.path)" }
            $stream = $entry.Open()
            try { $hash = [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($stream)).ToLowerInvariant() }
            finally { $stream.Dispose() }
            if ($hash -cne $row.sha256) { throw "Execution ZIP member SHA-256 differs: $($row.path)" }
            if (!$row.path.StartsWith('junit/', [StringComparison]::Ordinal)) { continue }

            $stream = $entry.Open()
            try {
                $xml = [Xml.XmlReader]::Create($stream, $settings)
                try {
                    $null = $xml.MoveToContent()
                    if ($xml.Name -cne 'testsuite' -or $entry.Name -cne "TEST-$($xml.GetAttribute('name')).xml" -or
                            $xml.GetAttribute('tests') -notmatch '^[1-9]\d*$' -or
                            $xml.GetAttribute('failures') -cne '0' -or $xml.GetAttribute('errors') -cne '0' -or
                            $xml.GetAttribute('skipped') -cne '0') {
                        throw "Execution ZIP contains an unexpected JUnit suite: $($row.path)"
                    }
                    $testCounts[$row.path.Split('/')[1]] += [int]$xml.GetAttribute('tests')
                } finally { $xml.Dispose() }
            } finally { $stream.Dispose() }
            $xmlCount++
        }
        foreach ($log in 'maven', 'android-gradle', 'ui-sanity-build', 'signed-build') {
            if (!$paths.Contains("logs/$log.log")) { throw "Missing original log: $log" }
        }
        if ($xmlCount -ne $inventory.junitXmlFiles -or $testCounts.maven -ne $MavenTests -or
                $testCounts['android-jvm'] -ne $AndroidJvmTests) {
            throw 'The JUnit populations differ from the qualified execution totals.'
        }
        [ordered]@{
            status = 'PASS'
            sourceCommit = $SourceCommit
            junitXmlFiles = $xmlCount
            mavenTests = $MavenTests
            androidJvmTests = $AndroidJvmTests
            files = $paths.Count
        }
    } finally { $archive.Dispose() }
}

function New-RentzExecutionArchive {
    param([string]$Evidence, [string]$Version, [string]$SourceCommit, [int]$MavenTests, [int]$AndroidJvmTests)

    $inputs = [ordered]@{
        'logs/maven.log' = 'regression/maven.log'
        'logs/android-gradle.log' = 'regression/android-jvm/gradle.log'
        'logs/ui-sanity-build.log' = 'ui-build/build.log'
        'logs/signed-build.log' = 'signed-build/build.log'
        'receipts/component.json' = 'regression/result.json'
        'receipts/android-jvm.json' = 'regression/android-jvm/result.json'
        'receipts/android-gradle-evidence.json' = 'regression/android-jvm/gradle-test-evidence.json'
        'receipts/signed-gradle-evidence.json' = 'signed-build/gradle-test-evidence.json'
    }
    $bootstrap = 'regression/maven-bootstrap.json'
    if (Test-Path -LiteralPath (Join-Path $Evidence $bootstrap) -PathType Leaf) {
        $inputs.Add('receipts/maven-bootstrap.json', $bootstrap)
    }
    $groups = [ordered]@{
        'atf-tests' = 'maven/atf-tests'
        'rentz-lab-app-game-core' = 'maven/game-core'
        'android-jvm' = 'android-jvm'
    }
    $xmlCount = 0
    foreach ($group in $groups.Keys) {
        $suites = @(Get-ChildItem -LiteralPath (Join-Path $Evidence "regression/$group") -File -Filter 'TEST-*.xml')
        if (!$suites.Count) { throw "No qualified JUnit suites in $group." }
        foreach ($suite in ($suites | Sort-Object Name)) {
            $inputs.Add("junit/$($groups[$group])/$($suite.Name)", "regression/$group/$($suite.Name)")
        }
        $xmlCount += $suites.Count
    }

    $name = "RentzLab-$Version-execution.zip"
    $path = Join-Path $Evidence $name
    $partial = "$path.partial"
    $zip = [IO.Compression.ZipFile]::Open($partial, [IO.Compression.ZipArchiveMode]::Create)
    try {
        try {
            $inventory = [ordered]@{
                schemaVersion = 1; sourceCommit = $SourceCommit; status = 'PASS'
                mavenTests = $MavenTests; androidJvmTests = $AndroidJvmTests; junitXmlFiles = $xmlCount
                files = @(foreach ($entry in $inputs.GetEnumerator()) {
                    $source = Join-Path $Evidence $entry.Value
                    Assert-AtfPhysicalPath -Path $source
                    $bytes = (Get-Item -LiteralPath $source).Length
                    $hash = (Get-FileHash -LiteralPath $source).Hash.ToLowerInvariant()
                    $null = [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $source, $entry.Key)
                    [ordered]@{ path = $entry.Key; bytes = $bytes; sha256 = $hash }
                })
            }
            $writer = [IO.StreamWriter]::new($zip.CreateEntry('inventory.json').Open())
            try { $writer.Write(($inventory | ConvertTo-Json -Depth 4)) }
            finally { $writer.Dispose() }
        } finally { $zip.Dispose() }

        $null = Read-RentzExecutionArchive -Path $partial -SourceCommit $SourceCommit -MavenTests $MavenTests -AndroidJvmTests $AndroidJvmTests
        [IO.File]::Move($partial, $path)
    } finally {
        if ([IO.File]::Exists($partial)) { [IO.File]::Delete($partial) }
    }
    [ordered]@{
        file = $name
        path = "reports/$name"
        bytes = (Get-Item -LiteralPath $path).Length
        sha256 = (Get-FileHash -LiteralPath $path).Hash.ToLowerInvariant()
    }
}

function Get-RentzCatalogReportPaths {
    param($Manifest, [string]$Version, [string]$Edition, [switch]$RequireArchive)

    $paths = [ordered]@{
        componentExtent = 'reports/component-suite-extent.html'
        nativeExtent = 'reports/android-extent.html'
    }
    $declared = $Manifest.qualification.catalogReports
    $archive = "reports/RentzLab-$Version-execution.zip"
    $publishedArchive = $archive -cin @($Manifest.integrity.files.path)
    if ($RequireArchive -or $declared.executionArchive -or $publishedArchive) {
        $paths.executionArchive = $archive
    }
    $names = @($declared.PSObject.Properties.Name | Where-Object { $_ })
    if ($names.Count -ne $paths.Count -or @($names | Where-Object { $_ -cnotin $paths.Keys }).Count) {
        throw "The catalog report declarations are incomplete on $Edition."
    }
    foreach ($key in $paths.Keys) {
        if ($declared.$key -cne $paths[$key]) {
            throw "The $key declaration differs from the expected report route on $Edition."
        }
    }
    return $paths
}

Export-ModuleMember -Function Read-RentzExecutionArchive,New-RentzExecutionArchive,Get-RentzCatalogReportPaths
