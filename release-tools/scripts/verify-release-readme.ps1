param(
    [Parameter(Mandatory)][string]$RagReport,
    [Parameter(Mandatory)][string]$PublicationEvidence,
    [Parameter(Mandatory)][string]$RunRoot,
    [switch]$Restricted,
    [string]$ComponentExtent = '',
    [string]$NativeExtent = '',
    [string]$ApkQualification = ''
)
$ErrorActionPreference = 'Stop'
$project = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
Import-Module (Join-Path $PSScriptRoot '../../scripts/InfrastructureWorkspaces.psm1') -Force
Import-Module (Join-Path $PSScriptRoot 'RentzExecutionArchive.psm1')
foreach($path in @($RagReport, $PublicationEvidence, $RunRoot)){
    Assert-AtfArtifactPath -Path $path -ProjectRoot $project
}
if(Test-Path -LiteralPath $RunRoot){throw 'Use a fresh external README verification directory.'}

function Confirm-RestrictedApk($Proof,[string]$File,[string]$Version,[string]$Source,[string]$Digest,[string]$SourceRepository){
    if($Proof.status -cne 'PASS' -or $Proof.scope -cne 'RESTRICTED_TEST_DISTRIBUTION' -or
        $Proof.version -cne $Version -or $Proof.sourceCommit -cne $Source){
        throw 'Restricted publication does not identify the qualified version and source.'
    }
    $copy = $Proof.authenticated
    if($copy.status -cne 'PASS' -or $copy.sha256 -cne $Digest -or
        ($copy.bytes -isnot [long] -and $copy.bytes -isnot [int]) -or $copy.bytes -le 0 -or
        -not (Test-Path -LiteralPath $File -PathType Leaf) -or
        (Get-Item -LiteralPath $File).Length -ne $copy.bytes -or
        (Get-FileHash -LiteralPath $File -Algorithm SHA256).Hash -ine $Digest){
        throw 'Authenticated APK bytes do not match the qualified artifact.'
    }
    switch -CaseSensitive ($copy.provider){
        'GitHub' {
            $repository = $Proof.releaseRepository
            $tag = "v$Version"
            $apk = "RentzLab-$Version.apk"
            if($SourceRepository -cnotmatch '^[A-Za-z0-9-]+/[A-Za-z0-9_.-]+$' -or
                $repository -cnotmatch '^[A-Za-z0-9-]+/[A-Za-z0-9_.-]+$' -or
                ($repository -split '/')[0] -cne ($SourceRepository -split '/')[0] -or
                $Proof.repositoryPrivate -isnot [bool] -or -not $Proof.repositoryPrivate -or
                $Proof.repositoryVisibility -cne 'private' -or $Proof.releaseId -le 0 -or
                $Proof.assetId -le 0 -or $Proof.releaseState -cne 'PUBLISHED' -or
                $Proof.tag -cne $tag -or $Proof.tagCommit -cne $Source -or $copy.http -ne 200 -or
                $Proof.releaseUrl -cne "https://github.com/$repository/releases/tag/$tag" -or
                $Proof.link -cne "https://github.com/$repository/releases/download/$tag/$apk"){
                throw 'GitHub distribution requires a published asset in a verified private repository, bound to the qualified tag.'
            }
            $checksum = Join-Path (Split-Path -Parent $File) "authenticated-$apk.sha256"
            if(-not (Test-Path -LiteralPath $checksum -PathType Leaf) -or
                [IO.File]::ReadAllText($checksum).Trim() -cne "$Digest  $apk"){
                throw 'The authenticated GitHub checksum does not match the qualified APK.'
            }
        }
        'Google Drive' {
            if($Proof.driveFileId -cnotmatch '^[A-Za-z0-9_-]{10,}$' -or
                $Proof.link -cnotmatch ('^https://drive\.google\.com/file/d/'+[regex]::Escape($Proof.driveFileId)+'/view(?:\?usp=drivesdk)?$')){
                throw 'Restricted publication does not identify the qualified Drive file.'
            }
            $permissions = @($Proof.permissions | Where-Object {$_})
            if(-not $permissions.Count -or
                -not @($permissions | Where-Object {$_.type -ceq 'user' -and $_.role -ceq 'owner'}).Count -or
                @($permissions | Where-Object {$_.type -cnotin @('user','group')}).Count){
                throw 'Restricted publication requires explicit Drive permissions and excludes anonymous or domain access.'
            }
        }
        default { throw 'Unknown authenticated APK provider.' }
    }
    return $Proof.link
}

function Confirm-ReadmeGameLinks([string]$Readme, [string]$DocumentationUrl, [string]$ApkUrl, [string]$BrowserUrl) {
    $text = $Readme.Replace("`r`n", "`n")
    $sections = [regex]::Matches($text, '(?ms)^## (?:The game|Jocul)[ \t]*(?:\n|\z)(.*?)(?=^## |\z)')
    if ($sections.Count -ne 1) { throw 'README must contain exactly one localized game section.' }

    $section = $sections[0]
    $lines = @($section.Groups[1].Value -split '\n' | ForEach-Object { $_.Trim() } | Where-Object { $_ })
    $expected = @($ApkUrl, $BrowserUrl)
    if ($lines.Count -ne $expected.Count) { throw 'Game section must contain exactly the APK link followed by the browser link.' }
    for ($i = 0; $i -lt $expected.Count; $i++) {
        $link = [regex]::Match($lines[$i], '^- \[[^\[\]]+\]\(([^()\s]+)\)$')
        if (!$link.Success -or $link.Groups[1].Value -cne $expected[$i]) {
            throw 'Game section links differ from the qualified APK and browser targets or their required order.'
        }
    }
    if(([regex]::Matches($text,[regex]::Escape($BrowserUrl))).Count -ne 1){
        throw 'README must contain exactly one current browser link.'
    }
    $outside = $text.Remove($section.Index, $section.Length)
    if($outside -notmatch ("\]\("+[regex]::Escape($DocumentationUrl)+"\)")){
        throw 'Release documentation must remain linked outside the game section.'
    }
    foreach ($link in [regex]::Matches($outside, '\]\(([^)\s]+)\)')) {
        if ($link.Groups[1].Value -match '/releases/(tag|download)/|\.apk(?:[?#].*)?$') {
            throw 'README contains another release or download link outside the game section.'
        }
    }
}

function Confirm-RetirementChannel([bool]$Restricted,$Catalog,$Proof,$Github,[string]$Version,[string]$Tag,[string]$Head,[string]$Repository) {
    if($Restricted){
        return $Proof.authenticated.provider -ceq 'GitHub' -and $Catalog.currentVersion -ceq $Version -and
            $Proof.latestTag -ceq $Tag -and $Proof.readmeCommit -ceq $Head
    }
    return $Catalog.currentVersion -ceq $Version -and $Github.repository -ceq $Repository -and
        $Github.latest -ceq $Tag -and $Github.releaseId -is [ValueType] -and
        ($Github.releaseId -is [long]-or$Github.releaseId -is [int]) -and $Github.releaseId -gt 0
}

function Confirm-RetirementReports($Gates,[string]$Source,[string]$ComponentExtent,[string]$NativeExtent,[string]$ProjectRoot) {
    $reports = [ordered]@{'component-extent-report'=$ComponentExtent;'native-ui-report'=$NativeExtent}
    foreach($id in $reports.Keys){
        $file = $reports[$id]
        $record = [ordered]@{gate=$id;status='BLOCKED';sourceCommit=$Source;path=$file}
        try {
            $claims = @($Gates | Where-Object {$_.id -ceq $id})
            if($claims.Count -ne 1 -or $claims[0].status -cne 'PASS'){
                throw 'Missing qualified report gate.'
            }
            $claim = $claims[0]
            if($claim.artifactSourceCommit -cne $Source -or
                $claim.receiptSha256 -cnotmatch '^[a-f0-9]{64}$' -or
                ($claim.artifactBytes -isnot [int] -and $claim.artifactBytes -isnot [long]) -or
                $claim.artifactBytes -le 0 -or $claim.artifactBytes -gt 128MB){
                throw 'Missing qualified report identity.'
            }
            if(!$file){throw 'Missing report file.'}
            $full = [IO.Path]::GetFullPath($file)
            Assert-AtfArtifactPath -Path $full -ProjectRoot $ProjectRoot
            if([IO.Path]::GetFileName($full) -cne [IO.Path]::GetFileName([string]$claim.receipt)){
                throw 'Report filename differs from the qualified artifact.'
            }
            $record.path = $full
            $stream = [IO.File]::Open($full,[IO.FileMode]::Open,[IO.FileAccess]::Read,[IO.FileShare]::Read)
            try {
                if($stream.Length -ne $claim.artifactBytes){throw 'Report length differs from the qualified artifact.'}
                $digest = [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($stream)).ToLowerInvariant()
                if($digest -cne $claim.receiptSha256){throw 'Report SHA-256 differs from the qualified artifact.'}
                $record.bytes = $stream.Length
                $record.sha256 = $digest
                $record.status = 'PASS'
            } finally {$stream.Dispose()}
        } catch {
            $record.reason = $_.Exception.Message
        }
        [pscustomobject]$record
    }
}

function Get-CatalogReportBlobHash([string]$ProjectRoot, [string]$Object) {
    $git = (Get-Command git -CommandType Application | Select-Object -First 1).Source
    $info = [Diagnostics.ProcessStartInfo]::new($git)
    $info.UseShellExecute = $false
    $info.RedirectStandardOutput = $true
    $info.RedirectStandardError = $true
    foreach ($arg in @('-C', $ProjectRoot, 'cat-file', 'blob', $Object)) {
        $info.ArgumentList.Add($arg)
    }

    $process = [Diagnostics.Process]::Start($info)
    if (!$process) { throw "Could not open Git report blob: $Object" }
    $sha = [Security.Cryptography.SHA256]::Create()
    try {
        $stderr = $process.StandardError.ReadToEndAsync()
        $digest = $sha.ComputeHash($process.StandardOutput.BaseStream)
        if (!$process.WaitForExit(5000) -or !$stderr.Wait(5000)) {
            throw "Timed out reading Git report blob: $Object"
        }
        if ($process.ExitCode) { throw "Could not read Git report blob: $Object" }
        return [Convert]::ToHexString($digest).ToLowerInvariant()
    } finally {
        if (!$process.HasExited) { $process.Kill(); $null = $process.WaitForExit(5000) }
        $sha.Dispose()
        $process.Dispose()
    }
}

function Confirm-CatalogReports($Gates, [string]$Source, [string]$Version, [string]$ApkSha256,
        [string]$ProjectRoot, [string]$Branch, [string]$Commit, $ExecutionArchive = $null) {
    $folder = "artifacts/$Version"
    $json = (git -C $ProjectRoot show "${Commit}:$folder/release-validation.json") -join [char]10
    if ($LASTEXITCODE) { throw "The published manifest is missing from $Branch." }
    $manifest = $json | ConvertFrom-Json
    if ($manifest.publication.state -cne 'PUBLISHED' -or $manifest.qualification.status -cne 'PASS' -or
            $manifest.release.versionName -cne $Version -or $manifest.release.sourceCommit -cne $Source -or
            $manifest.publication.sourceCommit -cne $Source -or $manifest.release.sha256 -cne $ApkSha256) {
        throw "The published manifest differs from the qualified release on $Branch."
    }

    $index = (git -C $ProjectRoot show "${Commit}:$folder/reports/README.md") -join [char]10
    if ($LASTEXITCODE) { throw "The published report index is missing from $Branch." }
    $copies = Get-RentzCatalogReportPaths -Manifest $manifest -Version $Version -Edition $Branch -RequireArchive:([bool]$ExecutionArchive)
    $required = [ordered]@{componentExtent='component-extent-report'; nativeExtent='native-ui-report'}

    foreach ($key in $required.Keys) {
        $path = $copies[$key]
        $file = [IO.Path]::GetFileName($path)
        $claim = @($Gates | Where-Object id -CEQ $required[$key])
        $original = $manifest.qualification.evidence.$key
        $entry = @($manifest.integrity.files | Where-Object path -CEQ $path)
        if (!$index.Contains("]($file)") -or $entry.Count -ne 1 -or
                $claim.Count -ne 1 -or $claim[0].status -cne 'PASS' -or $claim[0].artifactSourceCommit -cne $Source -or
                $claim[0].receipt -cne $file -or $claim[0].receiptSha256 -cnotmatch '^[a-f0-9]{64}$' -or
                $claim[0].artifactBytes -le 0 -or $claim[0].artifactBytes -gt 128MB -or
                $original.sha256 -cne $claim[0].receiptSha256 -or $original.bytes -ne $claim[0].artifactBytes -or
                $entry[0].sha256 -cne $claim[0].receiptSha256 -or $entry[0].bytes -ne $claim[0].artifactBytes) {
            throw "The $key route or inventory differs from the qualified Extent on $Branch."
        }

        $object = "${Commit}:$folder/$path"
        $bytes = git -C $ProjectRoot cat-file -s $object
        if ($LASTEXITCODE -or $bytes -cnotmatch '^[0-9]+$' -or [long]$bytes -ne $claim[0].artifactBytes -or
                (Get-CatalogReportBlobHash $ProjectRoot $object) -cne $claim[0].receiptSha256) {
            throw "The $key HTML differs from the qualified Extent on $Branch."
        }
        [ordered]@{branch=$Branch; commit=$Commit; version=$Version; gate=$required[$key]; path="$folder/$path"; bytes=[long]$bytes; sha256=$claim[0].receiptSha256}
    }

    if ($copies.executionArchive) {
        $path = $copies.executionArchive
        $file = [IO.Path]::GetFileName($path)
        $original = $manifest.qualification.evidence.executionArchive
        $entry = @($manifest.integrity.files | Where-Object path -CEQ $path)
        if (!$index.Contains("]($file)") -or $entry.Count -ne 1 -or
                $original.sha256 -cnotmatch '^[a-f0-9]{64}$' -or $original.bytes -le 0 -or
                $entry[0].sha256 -cne $original.sha256 -or $entry[0].bytes -ne $original.bytes -or
                ($ExecutionArchive -and ($ExecutionArchive.sha256 -cne $original.sha256 -or
                    $ExecutionArchive.bytes -ne $original.bytes))) {
            throw "The execution ZIP route or digest differs from the original on $Branch."
        }
        $object = "$($Commit):$folder/$path"
        $bytes = git -C $ProjectRoot cat-file -s $object
        if ($LASTEXITCODE -or $bytes -cnotmatch '^[0-9]+$' -or [long]$bytes -ne $original.bytes -or
                (Get-CatalogReportBlobHash $ProjectRoot $object) -cne $original.sha256) {
            throw "The execution ZIP differs from the original on $Branch."
        }
        [ordered]@{branch=$Branch; commit=$Commit; version=$Version; gate='execution-archive'; path="$folder/$path"; bytes=[long]$bytes; sha256=$original.sha256}
    }
}

$rag = Get-Content -LiteralPath $RagReport -Raw | ConvertFrom-Json
$source = $rag.candidate.sourceCommit
$version = $rag.candidate.candidateVersion
$digest = $rag.releaseWorkflow.artifactSha256
if($rag.releaseWorkflow.readyForMainPromotionReview -ne $true -or
    $source -cnotmatch '^[a-f0-9]{40}$' -or $version -cnotmatch '^\d+\.\d+\.\d+$' -or
    $digest -cnotmatch '^[a-f0-9]{64}$'){
    throw 'A qualified candidate, source commit and APK digest are required.'
}
$executionArchive = $null
if ($ApkQualification) {
    Assert-AtfArtifactPath -Path $ApkQualification -ProjectRoot $project
    Assert-AtfPhysicalPath -Path $ApkQualification
    $qualification = Get-Content -Raw -LiteralPath $ApkQualification | ConvertFrom-Json
    $executionArchive = $qualification.executionArchive
    if ($qualification.kind -cne 'apk-qualification' -or
            $qualification.status -cne 'READY_FOR_MAIN_PROMOTION_REVIEW' -or
            $qualification.sourceCommit -cne $source -or $qualification.version -cne $version -or
            $qualification.apkSha256 -cne $digest -or $executionArchive.path -cne "reports/RentzLab-$version-execution.zip" -or
            $executionArchive.sha256 -cnotmatch '^[a-f0-9]{64}$' -or $executionArchive.bytes -le 0) {
        throw 'The APK qualification receipt does not identify this release and its execution ZIP.'
    }
}
$requiredGates = @('offline-regression','component-extent-report','android-jvm','native-ui','native-ui-report','release-build','local-catalog')
foreach($gate in $requiredGates){
    if(@($rag.gates | Where-Object {$_.id -ceq $gate -and $_.status -ceq 'PASS'}).Count -ne 1){
        throw "Local qualification gate is missing: $gate"
    }
}
$tag = "v$version"
$apk = "RentzLab-$version.apk"
$repository = $rag.candidate.repository
if($Restricted){
    $proof = Get-Content -LiteralPath (Join-Path $PublicationEvidence 'restricted-download.json') -Raw | ConvertFrom-Json
    $direct = Confirm-RestrictedApk $proof (Join-Path $PublicationEvidence "authenticated-$apk") $version $source $digest $repository
    if($proof.authenticated.provider -ceq 'GitHub' -and
        ($proof.anonymous.repositoryApiHttp -ne 404 -or $proof.anonymous.directApkHttp -ne 404)){
        throw 'The private GitHub repository and direct asset must deny anonymous access.'
    }
    $releaseUrl = if($proof.authenticated.provider -ceq 'GitHub'){ $proof.releaseUrl }else{ "https://github.com/$repository/tree/$tag" }
}else{
    $github = Get-Content -LiteralPath (Join-Path $PublicationEvidence 'github-release.json') -Raw | ConvertFrom-Json
    $public = Get-Content -LiteralPath (Join-Path $PublicationEvidence 'public-download.json') -Raw | ConvertFrom-Json
    $releaseUrl = "https://github.com/$repository/releases/tag/$tag"
    if($github.stage -cne 'PUBLISHED_AND_AUTHENTICATED_DOWNLOAD_VERIFIED' -or $github.sourceCommit -cne $source -or
        $github.tag -cne $tag -or $github.latest -cne $tag -or $github.releaseUrl -cne $releaseUrl -or $github.apkSha256 -cne $digest -or
        $public.stage -cne 'ANONYMOUS_DOWNLOAD_VERIFIED' -or $public.authenticated -ne $false -or $public.bothApkArchivesVerified -ne $true){
        throw 'The published release and both download checks must identify the qualified APK.'
    }
    foreach($name in @($apk, "$apk.sha256")){
        $authenticated = @($github.assets | Where-Object name -CEQ $name)
        $anonymous = @($public.assets | Where-Object url -Like "*/$tag/$name")
        if($authenticated.Count -ne 1 -or $anonymous.Count -ne 1 -or
            $authenticated[0].http -ne 200 -or $anonymous[0].http -ne 200 -or
            $authenticated[0].sha256 -cne $anonymous[0].sha256 -or $authenticated[0].bytes -ne $anonymous[0].bytes){
            throw "Download evidence differs for $name"
        }
        foreach($channel in @('authenticated','anonymous')){
            $file = Join-Path $PublicationEvidence "$channel-$name"
            if((Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash -ine $anonymous[0].sha256 -or
                (Get-Item -LiteralPath $file).Length -ne $anonymous[0].bytes){
                throw "Downloaded bytes differ for $channel $name"
            }
        }
    }
    $publicApk = @($public.assets | Where-Object url -Like "*/$tag/$apk")[0]
    $direct = $publicApk.url
    if($publicApk.sha256 -cne $digest -or ([uri]$direct).Scheme -cne 'https' -or
        [IO.File]::ReadAllText((Join-Path $PublicationEvidence "anonymous-$apk.sha256")).Trim() -cne "$digest  $apk"){
        throw 'The public link or checksum content differs from the qualified APK.'
    }
}

$catalogRefs = if (!$Restricted) { @('refs/heads/main','refs/heads/main_RO') }
$remote = git -C $project ls-remote --symref origin HEAD "refs/tags/$tag" "refs/tags/$tag^{}" @catalogRefs
if($LASTEXITCODE){throw 'Could not inspect the remote default branch and release tag.'}
$headLine = @($remote | Where-Object {$_ -match '^[a-f0-9]{40}\s+HEAD$'})
$tagLines = @($remote | Where-Object {$_ -match ('^[a-f0-9]{40}\s+refs/tags/'+[regex]::Escape($tag)+'(?:\^\{\})?$')})
if($headLine.Count -ne 1 -or $source -cnotin @($tagLines | ForEach-Object {($_ -split '\s+')[0]})){
    throw 'The remote default branch or exact qualified tag is missing.'
}
$head = ($headLine[0] -split '\s+')[0]
git -C $project fetch --no-tags origin $head
if($LASTEXITCODE){throw 'Could not fetch the remote README commit.'}
git -C $project merge-base --is-ancestor $source $head
if($LASTEXITCODE){throw 'The pushed README must descend from the qualified source.'}
$readme = (git -C $project show ($head+':README.md')) -join "`n"
if($LASTEXITCODE){throw 'The pushed README is missing.'}
$catalog = (git -C $project show ($head+':artifacts/index.json')) -join "`n"
if($LASTEXITCODE){throw 'The pushed release catalog is missing.'}
$catalog = $catalog | ConvertFrom-Json
$readmeReleaseUrl = 'artifacts/README.md'
if($catalog.browserUrl -cne 'https://crististefanita.github.io/rentz/'){
    throw 'The pushed release catalog does not identify the governed browser game.'
}
git -C $project cat-file -e "${head}:$readmeReleaseUrl"
if ($LASTEXITCODE) { throw 'The pushed release documentation is missing.' }
Confirm-ReadmeGameLinks $readme $readmeReleaseUrl $direct $catalog.browserUrl
if($Restricted){
    $tracked = (git -C $project show ($head+":artifacts/restricted-$version.json")) -join "`n"
    if($LASTEXITCODE){throw 'The pushed restricted distribution record is missing.'}
    $tracked = $tracked | ConvertFrom-Json
    if(($catalog.currentVersion -cne $version -and $catalog.candidate.version -cne $version) -or
        $tracked.version -cne $version -or
        $tracked.sourceCommit -cne $source -or $tracked.apkSha256 -cne $digest -or $tracked.link -cne $direct -or
        $tracked.channel -cne 'authenticated-only'){
        throw 'The pushed restricted distribution record differs from the qualified download.'
    }
    if($proof.authenticated.provider -ceq 'GitHub' -and
        ($tracked.provider -cne 'GitHub' -or $tracked.releaseRepository -cne $proof.releaseRepository -or
         $tracked.releaseId -ne $proof.releaseId -or $tracked.assetId -ne $proof.assetId)){
        throw 'The pushed distribution record refers to a different GitHub release or asset.'
    }
}elseif($catalog.currentVersion -cne $version){
    throw 'The pushed release catalog does not identify the verified APK version.'
}

$catalogReports = @(if (!$Restricted) {
    $main = @($remote | Where-Object { $_ -cmatch '^([a-f0-9]{40})\s+refs/heads/main$' })
    $companion = @($remote | Where-Object { $_ -cmatch '^([a-f0-9]{40})\s+refs/heads/main_RO$' })
    if ($main.Count -ne 1 -or ($main[0] -split '\s+')[0] -cne $head -or $companion.Count -ne 1) {
        throw 'Public closeout requires the default main branch and the Romanian release branch.'
    }
    $roHead = ($companion[0] -split '\s+')[0]
    git -C $project fetch --no-tags origin $roHead | Out-Host
    if ($LASTEXITCODE) { throw 'Could not fetch the Romanian release catalog commit.' }
    $previous = $rag.candidate.lastPublishedVersion
    $previousSource = $rag.candidate.lastPublishedSourceCommit
    $baseline = @($rag.gates | Where-Object id -CEQ 'local-catalog')[0]
    if ($previous -cnotmatch '^\d+\.\d+\.\d+$' -or $previous -ceq $version -or
            $previousSource -cnotmatch '^[a-f0-9]{40}$') {
        throw 'Public closeout requires the qualified predecessor.'
    }
    $sourceIndex = git -C $project ls-tree --name-only $source -- artifacts/index.json
    if ($LASTEXITCODE) { throw 'Could not locate the qualified source catalog.' }
    $sourceCatalog = if ($sourceIndex -ceq 'artifacts/index.json') { 'artifacts' } else { 'release' }
    $manifestObject = $source + ":$sourceCatalog/$previous/release-validation.json"
    if ((Get-CatalogReportBlobHash $project $manifestObject) -cne $baseline.manifestSha256) {
        throw 'The predecessor manifest differs from the original local catalog gate.'
    }
    $previousJson = (git -C $project show $manifestObject) -join [char]10
    if ($LASTEXITCODE) { throw 'The qualified predecessor manifest is unavailable.' }
    $previousManifest = $previousJson | ConvertFrom-Json
    $archivedClaims = @(foreach ($report in @(
        @{key='componentExtent'; gate='component-extent-report'; file='component-suite-extent.html'},
        @{key='nativeExtent'; gate='native-ui-report'; file='android-extent.html'})) {
        $original = $previousManifest.qualification.evidence.($report.key)
        [pscustomobject]@{
            id=$report.gate; status=$previousManifest.qualification.status
            artifactSourceCommit=$previousSource; receipt=$report.file
            artifactBytes=$original.bytes; receiptSha256=$original.sha256
        }
    })
    $roCatalogJson = (git -C $project show ($roHead+':artifacts/index.json')) -join [char]10
    if ($LASTEXITCODE) { throw 'The Romanian release index is unavailable.' }
    $roCatalog = $roCatalogJson | ConvertFrom-Json
    foreach ($edition in @(
        @{branch='main'; commit=$head; index=$catalog},
        @{branch='main_RO'; commit=$roHead; index=$roCatalog})) {
        $versions = @($edition.index.versions)
        if ($edition.index.currentVersion -cne $version -or $versions.Count -ne 2 -or
                $versions[0] -cne $version -or $versions[1] -cne $previous -or $edition.index.candidate) {
            throw "Expected the current and previous published editions on $($edition.branch)."
        }
        Confirm-CatalogReports $rag.gates $source $version $digest $project $edition.branch $edition.commit $executionArchive
        $previousArchive = if ($previousManifest.qualification.catalogReports.executionArchive) {
            $previousManifest.qualification.evidence.executionArchive
        }
        Confirm-CatalogReports $archivedClaims $previousSource $previous $baseline.artifactSha256 $project $edition.branch $edition.commit $previousArchive
    }
})

$null = New-Item -ItemType Directory -Path $RunRoot
$report = Join-Path $RunRoot 'readme-publication.json'
$latestEligible = Confirm-RetirementChannel ([bool]$Restricted) $catalog $proof $github $version $tag $head $repository
$extentEvidence = @(if($latestEligible){
    Confirm-RetirementReports $rag.gates $source $ComponentExtent $NativeExtent $project
})
$retirementAllowed = $latestEligible -and $extentEvidence.Count -eq 2 -and
    @($extentEvidence | Where-Object status -CNE 'PASS').Count -eq 0
[ordered]@{
    gate = 'readme-publication'
    status = 'PASS'
    version = $version
    sourceCommit = $source
    readmeCommit = $head
    apkSha256 = $digest
    releaseUrl = $releaseUrl
    directApkUrl = $direct
    channel = $(if($Restricted){'authenticated-only'}else{'public'})
    authenticatedDownload = 'PASS'
    anonymousDownload = $(if(!$Restricted){'PASS'}elseif($proof.authenticated.provider -ceq 'GitHub'){'DENIED'}else{'NOT_APPLICABLE'})
    catalogReports = $catalogReports
    retirement = [ordered]@{
        allowed = [bool]$retirementAllowed
        latestTag = $(if($retirementAllowed){$tag}else{$null})
        qualificationSha256 = (Get-FileHash -LiteralPath $RagReport -Algorithm SHA256).Hash.ToLowerInvariant()
        extentEvidence = $extentEvidence
        preserveSourceTags = $true
        preserveAuditEvidence = $true
    }
} | ConvertTo-Json -Depth 4 | Set-Content -LiteralPath $report -Encoding utf8NoBOM
Write-Output $report
