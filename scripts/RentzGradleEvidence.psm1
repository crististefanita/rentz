function Get-RentzGradleSourceFingerprint($Manifest) {
    $rows = [string[]]@($Manifest | ForEach-Object { $_.path + [char]9 + $_.sha256.ToLowerInvariant() })
    [Array]::Sort($rows, [StringComparer]::Ordinal)
    $bytes = [Text.Encoding]::UTF8.GetBytes(($rows -join [char]10) + [char]10)
    [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant()
}

function Get-RentzEvidenceHash([string]$Path) {
    Assert-AtfPhysicalPath -Path $Path
    (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToLowerInvariant()
}

function Get-RentzGradleXmlRows([string]$Directory, [string]$Module) {
    foreach ($file in Get-ChildItem -LiteralPath $Directory -File -Filter 'TEST-*.xml' | Sort-Object Name) {
        Assert-AtfPhysicalPath -Path $file.FullName
        $settings = [Xml.XmlReaderSettings]::new()
        $settings.DtdProcessing = [Xml.DtdProcessing]::Prohibit
        $reader = [Xml.XmlReader]::Create($file.FullName, $settings)
        try { $xml = [Xml.XmlDocument]::new(); $xml.Load($reader) }
        finally { $reader.Dispose() }
        $suite = $xml.DocumentElement
        $name = $suite.GetAttribute('name')
        $tests = [int]$suite.GetAttribute('tests')
        if ($suite.LocalName -cne 'testsuite' -or $file.Name -cne "TEST-$name.xml" -or $tests -lt 1 -or
                $suite.SelectNodes('testcase').Count -ne $tests -or
                $suite.SelectNodes('testcase/failure|testcase/error|testcase/skipped').Count -or
                @(@('failures','errors','skipped') | Where-Object { $suite.GetAttribute($_) -cne '0' }).Count) {
            throw "Gradle test XML is incomplete or failing: $($file.Name)"
        }
        [ordered]@{
            module=$Module; name=$name; tests=$tests; failures=0; errors=0; skipped=0
            file=$file.Name; sha256=(Get-RentzEvidenceHash $file.FullName)
        }
    }
}

function Copy-RentzGradleXml([string]$Stage, [string]$RunRoot, [string]$Module, [switch]$Regression) {
    $task = if ($Module -ceq 'app') { 'testDebugUnitTest' } else { 'test' }
    $from = Join-Path $Stage "$Module/build/test-results/$task"
    if (!(Test-Path -LiteralPath $from -PathType Container)) { return }
    $to = if ($Regression) { $RunRoot } else { Join-Path $RunRoot "tests/$Module" }
    $null = New-Item -ItemType Directory -Force -Path $to
    Get-ChildItem -LiteralPath $from -File -Filter 'TEST-*.xml' | Copy-Item -Destination $to
}

function Assert-RentzGradleTaskLog([string]$Log, [string]$Task, [string]$Decision) {
    $expected = '> Task ' + $Task
    if ($Decision -ceq 'REUSED') { $expected += ' SKIPPED' }
    $lines = @(Get-Content -LiteralPath $Log | Where-Object { $_ -match ('^> Task ' + [regex]::Escape($Task) + '(?: |$)') })
    if ($lines.Count -ne 1 -or $lines[0] -cne $expected -or
            !(Select-String -LiteralPath $Log -Pattern '^BUILD SUCCESSFUL(?: |$)' -Quiet)) {
        throw "Gradle log does not attest $Decision for $Task."
    }
}

function Get-RentzOriginalGradleTask([string]$Run, [string]$Receipt, [string]$Module,
        [string]$SourceCommit, [string]$SourceFingerprint, [string]$ProjectRoot) {
    try {
        Assert-AtfArtifactPath -Path $Run -ProjectRoot $ProjectRoot
        $parent = Join-Path $Run $Receipt
        $parentDigest = Get-RentzEvidenceHash $parent
        $producer = Get-Content -Raw -LiteralPath $parent | ConvertFrom-Json
        $sealFile = Join-Path $Run 'gradle-test-evidence.json'
        $digest = Get-RentzEvidenceHash $sealFile
        $seal = Get-Content -Raw -LiteralPath $sealFile | ConvertFrom-Json
        if (!$SourceCommit -or $producer.status -cne 'PASS' -or $producer.sourceCommit -cne $SourceCommit -or
                $producer.gradleTestEvidenceSha256 -cne $digest -or $seal.schemaVersion -ne 1 -or
                $seal.sourceCommit -cne $SourceCommit -or $seal.sourceFingerprint -cne $SourceFingerprint) {
            return $null
        }
        $logName = if ($Receipt -ceq 'result.json') { 'gradle.log' } else { 'build.log' }
        $log = Join-Path $Run $logName
        $rows = @($seal.tasks | Where-Object module -CEQ $Module)
        if ($rows.Count -ne 1 -or $rows[0].decision -cne 'EXECUTED' -or $seal.log -cne $logName -or
                $seal.logSha256 -cne (Get-RentzEvidenceHash $log)) { return $null }
        $task = $rows[0]
        $decisionPath = Join-Path $Run "gradle-tests/$Module.json"
        $record = Get-Content -Raw -LiteralPath $decisionPath | ConvertFrom-Json
        $expectedTask = if ($Module -ceq 'app') { ':app:testDebugUnitTest' } else { ':game-core:test' }
        if ($task.task -cne $expectedTask -or $task.inputsSha256 -cnotmatch '^[a-f0-9]{64}$' -or
                $task.decisionSha256 -cne (Get-RentzEvidenceHash $decisionPath) -or $record.task -cne $expectedTask -or
                $record.inputsSha256 -cne $task.inputsSha256 -or $record.decision -cne 'EXECUTED') { return $null }
        Assert-RentzGradleTaskLog $log $task.task 'EXECUTED'
        $from = if ($Receipt -ceq 'result.json') { $Run } else { Join-Path $Run "tests/$Module" }
        $actual = @(Get-RentzGradleXmlRows $from $Module)
        if (!$actual.Count -or $actual.Count -ne $task.xml.Count) { return $null }
        foreach ($row in $actual) {
            $expected = @($task.xml | Where-Object file -CEQ $row.file)
            if ($expected.Count -ne 1 -or $row.sha256 -cne $expected[0].sha256 -or
                    $row.tests -ne $expected[0].tests -or $row.name -cne $expected[0].name) { return $null }
        }
        [pscustomobject]@{
            inputsSha256=$task.inputsSha256; directory=$from; xml=$actual
            origin=[ordered]@{run=$Run; receiptSha256=$parentDigest; sealSha256=$digest}
        }
    } catch {
        # Old, missing or invalid evidence cannot suppress a Gradle test.
        return $null
    }
}

function New-RentzGradleEvidencePlan([string]$RunRoot, [string]$SourceFingerprint, [hashtable]$Originals) {
    $directory = Join-Path $RunRoot 'gradle-tests'
    $null = New-Item -ItemType Directory -Path $directory
    $reuse = @{}
    foreach ($name in $Originals.Keys) { $reuse[$name] = @{inputsSha256=$Originals[$name].inputsSha256} }
    $plan = Join-Path $directory 'plan.json'
    [ordered]@{sourceFingerprint=$SourceFingerprint; reuse=$reuse} |
        ConvertTo-Json -Depth 4 | Set-Content -LiteralPath $plan -Encoding utf8NoBOM
    $plan
}

function Save-RentzGradleTestEvidence([string]$RunRoot, [string]$Stage, [string]$Log, [string]$SourceCommit,
        [string]$SourceFingerprint, [string[]]$Modules, [hashtable]$Originals, [switch]$Regression) {
    $tasks = @(foreach ($module in $Modules) {
        $decisionPath = Join-Path $RunRoot "gradle-tests/$module.json"
        $record = Get-Content -Raw -LiteralPath $decisionPath | ConvertFrom-Json
        $task = if ($module -ceq 'app') { ':app:testDebugUnitTest' } else { ':game-core:test' }
        if ($record.task -cne $task -or $record.decision -cnotin @('REUSED','EXECUTED') -or
                $record.inputsSha256 -cnotmatch '^[a-f0-9]{64}$') { throw "Missing Gradle task decision for $task." }
        Assert-RentzGradleTaskLog (Join-Path $RunRoot $Log) $task $record.decision
        $to = if ($Regression) { $RunRoot } else { Join-Path $RunRoot "tests/$module" }
        $null = New-Item -ItemType Directory -Force -Path $to
        $origin = $null
        if ($record.decision -ceq 'REUSED') {
            $original = $Originals[$module]
            if (!$original -or $original.inputsSha256 -cne $record.inputsSha256) {
                throw "Gradle skipped without an admitted original for $task."
            }
            foreach ($row in $original.xml) {
                $file = Join-Path $original.directory $row.file
                if ((Get-RentzEvidenceHash $file) -cne $row.sha256) { throw "The original XML changed: $file" }
                Copy-Item -LiteralPath $file -Destination $to
                if ((Get-RentzEvidenceHash (Join-Path $to $row.file)) -cne $row.sha256) { throw 'Copied Gradle XML changed.' }
            }
            $origin = $original.origin
        } else {
            Copy-RentzGradleXml $Stage $RunRoot $module -Regression:$Regression
        }
        $xml = @(Get-RentzGradleXmlRows $to $module)
        if (!$xml.Count) { throw "Gradle task did not retain any XML: $task" }
        [ordered]@{
            module=$module; task=$task; decision=$record.decision; reason=$record.reason
            inputsSha256=$record.inputsSha256; decisionSha256=(Get-RentzEvidenceHash $decisionPath); origin=$origin; xml=$xml
        }
    })
    $seal = Join-Path $RunRoot 'gradle-test-evidence.json'
    [ordered]@{
        schemaVersion=1; sourceCommit=$SourceCommit; sourceFingerprint=$SourceFingerprint
        log=$Log; logSha256=(Get-RentzEvidenceHash (Join-Path $RunRoot $Log)); tasks=$tasks
    } | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath $seal -Encoding utf8NoBOM
    [pscustomobject]@{sha256=(Get-RentzEvidenceHash $seal); tests=@($tasks | ForEach-Object {$_.xml})}
}

Export-ModuleMember -Function Get-RentzGradleSourceFingerprint, Get-RentzOriginalGradleTask, New-RentzGradleEvidencePlan, Save-RentzGradleTestEvidence, Copy-RentzGradleXml
