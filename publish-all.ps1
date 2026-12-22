[CmdletBinding()]
param(
    [switch]$DryRun,
    [ValidateSet('both', 'cf', 'mr')]
    [string]$Platform = 'both',
    [ValidateSet('release', 'beta', 'alpha')]
    [string]$ReleaseType = 'release',
    [string]$CurseForgeProjectId = '1604834',
    [string]$ModrinthProjectId = 'T3LYdecW',
    [string]$ChangelogPath = '',
    [string[]]$Targets = @()
)

$ErrorActionPreference = 'Stop'
$Root = $PSScriptRoot
$WorkspaceParent = Split-Path -Parent $Root.TrimEnd('\', '/')
$ModsDir = Join-Path (Join-Path $WorkspaceParent 'mods') 'camera_lockon'

function Read-GradleProps {
    param([string]$Path)
    $map = @{}
    if (Test-Path $Path) {
        Get-Content $Path | ForEach-Object {
            if ($_ -match '^\s*([^#=\s]+)\s*=\s*(.*)$') {
                $map[$matches[1]] = $matches[2].Trim()
            }
        }
    }
    return $map
}

$rootProps = Read-GradleProps (Join-Path $Root 'gradle.properties')
$RootModVersion = $rootProps['mod_version']
if (-not $RootModVersion) { throw 'Could not read mod_version from gradle.properties' }

# All 20 Camera Lock-On Stonecutter ports (client-side only)
$AllPorts = @(
    # Fabric (7)
    @{ Target = '1.20.1';           Loader = 'fabric';   Label = '1.20.1'; GameVersions = @('1.20.1');                   Java = 'Java 17'; CfLoaders = @('Fabric');             MrLoaders = @('fabric', 'quilt') },
    @{ Target = '1.21.1';           Loader = 'fabric';   Label = '1.21.1'; GameVersions = @('1.21.1');                   Java = 'Java 21'; CfLoaders = @('Fabric');             MrLoaders = @('fabric', 'quilt') },
    @{ Target = '1.21.11';          Loader = 'fabric';   Label = '1.21.11';GameVersions = @('1.21.11');                  Java = 'Java 21'; CfLoaders = @('Fabric');             MrLoaders = @('fabric', 'quilt') },
    @{ Target = '26.1';             Loader = 'fabric';   Label = '26.1';   GameVersions = @('26.1', '26.1.1', '26.1.2'); Java = 'Java 25'; CfLoaders = @('Fabric');             MrLoaders = @('fabric', 'quilt') },
    @{ Target = '26.2';             Loader = 'fabric';   Label = '26.2';   GameVersions = @('26.2');                     Java = 'Java 25'; CfLoaders = @('Fabric');             MrLoaders = @('fabric', 'quilt') },
    @{ Target = '26.3';             Loader = 'fabric';   Label = '26.3';   GameVersions = @('26.3');                     Java = 'Java 25'; CfLoaders = @('Fabric');             MrLoaders = @('fabric', 'quilt') },
    @{ Target = '26.4';             Loader = 'fabric';   Label = '26.4';   GameVersions = @('26.4', '26.4.1');           Java = 'Java 25'; CfLoaders = @('Fabric');             MrLoaders = @('fabric', 'quilt') },
    # NeoForge (6)
    @{ Target = '1.21.1-neoforge';  Loader = 'neoforge'; Label = '1.21.1'; GameVersions = @('1.21.1');                   Java = 'Java 21'; CfLoaders = @('NeoForge');           MrLoaders = @('neoforge') },
    @{ Target = '1.21.11-neoforge'; Loader = 'neoforge'; Label = '1.21.11';GameVersions = @('1.21.11');                  Java = 'Java 21'; CfLoaders = @('NeoForge');           MrLoaders = @('neoforge') },
    @{ Target = '26.1-neoforge';    Loader = 'neoforge'; Label = '26.1.2'; GameVersions = @('26.1', '26.1.1', '26.1.2'); Java = 'Java 25'; CfLoaders = @('NeoForge');           MrLoaders = @('neoforge') },
    @{ Target = '26.2-neoforge';    Loader = 'neoforge'; Label = '26.2';   GameVersions = @('26.2');                     Java = 'Java 25'; CfLoaders = @('NeoForge');           MrLoaders = @('neoforge') },
    @{ Target = '26.3-neoforge';    Loader = 'neoforge'; Label = '26.3';   GameVersions = @('26.3');                     Java = 'Java 25'; CfLoaders = @('NeoForge');           MrLoaders = @('neoforge') },
    @{ Target = '26.4-neoforge';    Loader = 'neoforge'; Label = '26.4';   GameVersions = @('26.4', '26.4.1');           Java = 'Java 25'; CfLoaders = @('NeoForge');           MrLoaders = @('neoforge') },
    # Forge (7) — 1.20.1 Forge JAR is also compatible with NeoForge 1.20.1
    @{ Target = '1.20.1-forge';     Loader = 'forge';    Label = '1.20.1'; GameVersions = @('1.20.1');                   Java = 'Java 17'; CfLoaders = @('Forge', 'NeoForge');  MrLoaders = @('forge', 'neoforge') },
    @{ Target = '1.21.1-forge';     Loader = 'forge';    Label = '1.21.1'; GameVersions = @('1.21.1');                   Java = 'Java 21'; CfLoaders = @('Forge');              MrLoaders = @('forge') },
    @{ Target = '1.21.11-forge';    Loader = 'forge';    Label = '1.21.11';GameVersions = @('1.21.11');                  Java = 'Java 21'; CfLoaders = @('Forge');              MrLoaders = @('forge') },
    @{ Target = '26.1-forge';       Loader = 'forge';    Label = '26.1.2'; GameVersions = @('26.1', '26.1.1', '26.1.2'); Java = 'Java 25'; CfLoaders = @('Forge');              MrLoaders = @('forge') },
    @{ Target = '26.2-forge';       Loader = 'forge';    Label = '26.2';   GameVersions = @('26.2');                     Java = 'Java 25'; CfLoaders = @('Forge');              MrLoaders = @('forge') },
    @{ Target = '26.3-forge';       Loader = 'forge';    Label = '26.3';   GameVersions = @('26.3');                     Java = 'Java 25'; CfLoaders = @('Forge');              MrLoaders = @('forge') },
    @{ Target = '26.4-forge';       Loader = 'forge';    Label = '26.4';   GameVersions = @('26.4', '26.4.1');           Java = 'Java 25'; CfLoaders = @('Forge');              MrLoaders = @('forge') }
)

if ($Targets -and $Targets.Count -gt 0) {
    $selected = @($AllPorts | Where-Object { $Targets -contains $_.Target })
    if ($selected.Count -ne $Targets.Count) {
        $known = $AllPorts | ForEach-Object { $_.Target }
        $unknown = $Targets | Where-Object { $known -notcontains $_ }
        throw "Unknown target(s): $($unknown -join ', ')"
    }
} else {
    $selected = $AllPorts
}

$plan = @()
$missing = @()
foreach ($p in $selected) {
    $targetProps = Read-GradleProps (Join-Path $Root "versions\$($p.Target)\gradle.properties")
    $ver = if ($targetProps.ContainsKey('mod_version') -and $targetProps['mod_version']) { $targetProps['mod_version'] } else { $RootModVersion }
    $jarName = "camera-lock-on-$ver+$($p.Loader)-$($p.Label).jar"
    $jarPath = Join-Path $ModsDir $jarName
    if (-not (Test-Path $jarPath)) {
        $missing += $jarName
    } else {
        $plan += [PSCustomObject]@{
            Port    = $p
            Version = $ver
            JarName = $jarName
            JarPath = $jarPath
            SizeKB  = [math]::Round((Get-Item $jarPath).Length / 1KB, 1)
        }
    }
}

if ($missing.Count -gt 0) {
    throw "Missing $($missing.Count) JAR(s) in ${ModsDir}:`n  - $($missing -join "`n  - ")"
}

function Get-ChangelogForVersion {
    param([string]$Version)
    if ($ChangelogPath) {
        if (-not (Test-Path $ChangelogPath)) { throw "Changelog file not found: $ChangelogPath" }
        return (Get-Content $ChangelogPath -Raw -Encoding UTF8).Trim()
    }
    $shortCl = Join-Path $Root 'mats\changelog.md'
    if (Test-Path $shortCl) {
        $raw = Get-Content $shortCl -Raw -Encoding UTF8
        if ($raw -match "(?s)(## What's New in v$([regex]::Escape($Version))\b.*?)(?=\r?\n---\r?\n|\r?\n## What's New in v|\z)") {
            return $matches[1].Trim()
        }
    }
    $fullCl = Join-Path $Root 'CHANGELOG.md'
    if (Test-Path $fullCl) {
        $raw = Get-Content $fullCl -Raw -Encoding UTF8
        if ($raw -match "(?s)(## \[$([regex]::Escape($Version))\].*?)(?=\r?\n---\r?\n|\r?\n## \[|\z)") {
            return $matches[1].Trim()
        }
    }
    return "Release v$Version"
}

$doCf = ($Platform -eq 'both' -or $Platform -eq 'cf')
$doMr = ($Platform -eq 'both' -or $Platform -eq 'mr')

Write-Host "=== Velorise Camera Lock-On Publisher ===" -ForegroundColor Cyan
Write-Host "Platform       : $Platform (CurseForge=$doCf, Modrinth=$doMr)" -ForegroundColor Cyan
Write-Host "CF Project ID  : $CurseForgeProjectId" -ForegroundColor Cyan
Write-Host "MR Project ID  : $ModrinthProjectId" -ForegroundColor Cyan
Write-Host "Ports selected : $($plan.Count) / $($AllPorts.Count)" -ForegroundColor Cyan
Write-Host "Release type   : $ReleaseType" -ForegroundColor Cyan
Write-Host "DryRun         : $DryRun" -ForegroundColor Cyan
Write-Host ""

$plan | ForEach-Object {
    [PSCustomObject]@{
        Target       = $_.Port.Target
        Version      = $_.Version
        Jar          = $_.JarName
        SizeKB       = $_.SizeKB
        CfLoaders    = ($_.Port.CfLoaders -join ',')
        MrLoaders    = ($_.Port.MrLoaders -join ',')
        GameVersions = ($_.Port.GameVersions -join ',')
        Java         = $_.Port.Java
    }
} | Format-Table -AutoSize

$cfToken = $env:CURSEFORGE_TOKEN
if (-not $cfToken) { $cfToken = [Environment]::GetEnvironmentVariable('CURSEFORGE_TOKEN', 'User') }
$mrToken = $env:MODRINTH_TOKEN
if (-not $mrToken) { $mrToken = [Environment]::GetEnvironmentVariable('MODRINTH_TOKEN', 'User') }

if ($DryRun) {
    Write-Host "[DRY RUN] Setup check:" -ForegroundColor Yellow
    Write-Host "  CURSEFORGE_TOKEN      : $(if ($cfToken) { 'SET' } else { 'MISSING' })"
    Write-Host "  CurseForge Project ID : $CurseForgeProjectId"
    Write-Host "  MODRINTH_TOKEN        : $(if ($mrToken) { 'SET' } else { 'MISSING' })"
    Write-Host "  Modrinth Project ID   : $ModrinthProjectId"
    Write-Host "[DRY RUN] All $($plan.Count) JARs verified. No files uploaded." -ForegroundColor Yellow
    exit 0
}

if ($doCf) {
    if (-not $cfToken) { throw 'Missing CURSEFORGE_TOKEN. Run: setx CURSEFORGE_TOKEN "your_token" and reopen PowerShell.' }
    if (-not $CurseForgeProjectId) { throw 'Missing CurseForge Project ID.' }
}
if ($doMr) {
    if (-not $mrToken) { throw 'Missing MODRINTH_TOKEN. Run: setx MODRINTH_TOKEN "your_token" and reopen PowerShell.' }
    if (-not $ModrinthProjectId) { throw 'Missing Modrinth Project ID.' }
}

$cfResults = @()
if ($doCf) {
    Write-Host "`n--- Uploading to CurseForge (Project $CurseForgeProjectId) ---" -ForegroundColor Cyan
    $versionsJson = & curl.exe -sSL -H "X-Api-Token: $cfToken" "https://minecraft.curseforge.com/api/game/versions"
    if ($LASTEXITCODE -ne 0 -or -not $versionsJson) { throw 'Failed to fetch CurseForge game versions API.' }
    $cfVersions = $versionsJson | ConvertFrom-Json
    if ($cfVersions -isnot [System.Array]) { throw "Unexpected CurseForge versions API response: $versionsJson" }

    $versionMap = @{}
    foreach ($v in $cfVersions) {
        if (-not $versionMap.ContainsKey($v.name)) {
            $versionMap[$v.name] = [System.Collections.Generic.List[object]]::new()
        }
        $versionMap[$v.name].Add($v)
    }

    function Resolve-CfVersionId {
        param([string]$Name, [switch]$Optional, [switch]$IsGameVersion)
        if (-not $versionMap.ContainsKey($Name)) {
            if ($Optional) { return $null }
            throw "CurseForge game version tag not found: '$Name'"
        }
        $items = $versionMap[$Name]
        if ($IsGameVersion) {
            # Exclude TypeId=615 (Addons) and TypeId=1 (legacy/duplicate)
            $mc = $items | Where-Object { $_.gameVersionTypeID -ne 615 -and $_.gameVersionTypeID -ne 1 } | Select-Object -First 1
            if ($mc) { return [int]$mc.id }
        }
        return [int]$items[0].id
    }

    foreach ($item in $plan) {
        $p = $item.Port
        $ids = [System.Collections.Generic.List[int]]::new()
        foreach ($gv in $p.GameVersions) {
            $id = Resolve-CfVersionId -Name $gv -IsGameVersion -Optional:($gv -eq '26.4.1')
            if ($null -ne $id) { $ids.Add($id) }
        }
        foreach ($ldr in $p.CfLoaders) { $ids.Add((Resolve-CfVersionId -Name $ldr)) }
        $ids.Add((Resolve-CfVersionId -Name 'Client'))
        $ids.Add((Resolve-CfVersionId -Name $p.Java))

        $changelog = Get-ChangelogForVersion -Version $item.Version
        $meta = @{
            changelog     = $changelog
            changelogType = 'markdown'
            displayName   = $item.JarName
            gameVersions  = ($ids | Select-Object -Unique)
            releaseType   = $ReleaseType
        } | ConvertTo-Json -Depth 6 -Compress

        $metaFile = [System.IO.Path]::GetTempFileName()
        try {
            [System.IO.File]::WriteAllText($metaFile, $meta, [System.Text.UTF8Encoding]::new($false))
            Write-Host "[CF] Uploading $($item.JarName)..." -NoNewline
            $resp = & curl.exe -sSL -w "`n%{http_code}" `
                -H "X-Api-Token: $cfToken" `
                -F "metadata=<$metaFile;type=application/json" `
                -F "file=@$($item.JarPath)" `
                "https://minecraft.curseforge.com/api/projects/$CurseForgeProjectId/upload-file"
            $lines = $resp -split "`r?`n"
            $httpCode = $lines[-1]
            $body = ($lines[0..($lines.Count - 2)] -join "`n").Trim()
            if ($httpCode -eq '200') {
                $parsed = $body | ConvertFrom-Json
                Write-Host " OK (fileId=$($parsed.id))" -ForegroundColor Green
                $cfResults += [PSCustomObject]@{ Platform = 'CF'; Jar = $item.JarName; Status = 'OK'; Id = $parsed.id }
            } else {
                Write-Host " FAILED (HTTP $httpCode): $body" -ForegroundColor Red
                $cfResults += [PSCustomObject]@{ Platform = 'CF'; Jar = $item.JarName; Status = "FAIL ($httpCode)"; Id = '' }
            }
        } finally {
            Remove-Item $metaFile -Force -ErrorAction SilentlyContinue
        }
    }
}

$mrResults = @()
if ($doMr) {
    Write-Host "`n--- Uploading to Modrinth (Project $ModrinthProjectId) ---" -ForegroundColor Cyan
    foreach ($item in $plan) {
        $p = $item.Port
        $changelog = Get-ChangelogForVersion -Version $item.Version
        $deps = @()
        if ($p.Loader -eq 'fabric') {
            $deps += @{ project_id = 'P7dR8mSH'; dependency_type = 'required' } # Fabric API
        }

        $data = @{
            name            = "Camera Lock-On $($item.Version) ($($p.Loader) $($p.Label))"
            version_number  = $item.Version
            changelog       = $changelog
            dependencies    = $deps
            game_versions   = $p.GameVersions
            version_type    = $ReleaseType
            loaders         = $p.MrLoaders
            featured        = $false
            project_id      = $ModrinthProjectId
            file_parts      = @('file')
            primary_file    = 'file'
        } | ConvertTo-Json -Depth 6 -Compress

        $dataFile = [System.IO.Path]::GetTempFileName()
        try {
            [System.IO.File]::WriteAllText($dataFile, $data, [System.Text.UTF8Encoding]::new($false))
            Write-Host "[MR] Uploading $($item.JarName)..." -NoNewline
            $resp = & curl.exe -sSL -w "`n%{http_code}" `
                -H "Authorization: $mrToken" `
                -H "User-Agent: velorise2206/camera-lock-on/publish-all.ps1" `
                -F "data=<$dataFile;type=application/json" `
                -F "file=@$($item.JarPath)" `
                "https://api.modrinth.com/v2/version"
            $lines = $resp -split "`r?`n"
            $httpCode = $lines[-1]
            $body = ($lines[0..($lines.Count - 2)] -join "`n").Trim()
            if ($httpCode -eq '200' -or $httpCode -eq '201') {
                $parsed = $body | ConvertFrom-Json
                Write-Host " OK (versionId=$($parsed.id))" -ForegroundColor Green
                $mrResults += [PSCustomObject]@{ Platform = 'MR'; Jar = $item.JarName; Status = 'OK'; Id = $parsed.id }
            } else {
                Write-Host " FAILED (HTTP $httpCode): $body" -ForegroundColor Red
                $mrResults += [PSCustomObject]@{ Platform = 'MR'; Jar = $item.JarName; Status = "FAIL ($httpCode)"; Id = '' }
            }
        } finally {
            Remove-Item $dataFile -Force -ErrorAction SilentlyContinue
        }
    }
}

$allResults = @($cfResults) + @($mrResults)
Write-Host "`n=== Upload Summary ===" -ForegroundColor Cyan
$allResults | Format-Table -AutoSize
$failed = @($allResults | Where-Object { $_.Status -ne 'OK' })
if ($failed.Count -gt 0) {
    throw "$($failed.Count) upload(s) failed!"
}
Write-Host "All $($allResults.Count) upload(s) completed!" -ForegroundColor Green
