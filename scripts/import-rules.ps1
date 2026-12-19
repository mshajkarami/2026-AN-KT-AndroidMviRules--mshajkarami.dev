<#
.SYNOPSIS
  Imports Android MVI, Clean Architecture rules, starter templates, Detekt config,
  and the zero-dependency JUnit ArchitectureRulesTest into any target Android project.

.EXAMPLE
  .\scripts\import-rules.ps1 -TargetProject "D:\Projects\MyAndroidApp" -BasePackage "com.example.myapp"
#>
param(
    [Parameter(Mandatory = $true)]
    [string]$TargetProject,

    [Parameter(Mandatory = $true)]
    [string]$BasePackage,

    [switch]$IncludeUiHelpers,
    [switch]$IncludeDetekt
)

$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
$TargetRoot = (Resolve-Path $TargetProject).Path
$PackagePath = $BasePackage -replace '\.', '\'

$MainJavaDir = Join-Path $TargetRoot "app\src\main\java\$PackagePath"
$TestJavaDir = Join-Path $TargetRoot "app\src\test\java\$PackagePath"

function Copy-TemplateWithPackage {
    param([string]$SourceFile, [string]$DestFile)
    $DestParent = Split-Path -Parent $DestFile
    if (-not (Test-Path $DestParent)) {
        New-Item -ItemType Directory -Path $DestParent -Force | Out-Null
    }
    $content = Get-Content -Raw -Encoding UTF8 $SourceFile
    $rewritten = $content -replace 'dev\.mshajkarami', $BasePackage
    Set-Content -Path $DestFile -Value $rewritten -Encoding UTF8 -NoNewline
    Write-Host "  [+] Imported: $DestFile" -ForegroundColor Green
}

Write-Host "Importing Android MVI & Clean Architecture rules into: $TargetRoot" -ForegroundColor Cyan

# 1. Master AGENTS.md rules
Copy-Item -Path (Join-Path $RepoRoot "AGENTS.md") -Destination (Join-Path $TargetRoot "AGENTS.md") -Force
Write-Host "  [+] Imported: $(Join-Path $TargetRoot 'AGENTS.md')" -ForegroundColor Green

# 2. Core MVI Templates
Copy-TemplateWithPackage (Join-Path $RepoRoot "templates\mvi\MviContract.kt") (Join-Path $MainJavaDir "core\mvi\MviContract.kt")
Copy-TemplateWithPackage (Join-Path $RepoRoot "templates\mvi\BaseMviViewModel.kt") (Join-Path $MainJavaDir "core\mvi\BaseMviViewModel.kt")

# 3. Automated JUnit Architecture Gate
Copy-TemplateWithPackage (Join-Path $RepoRoot "templates\tests\ArchitectureRulesTest.kt") (Join-Path $TestJavaDir "architecture\ArchitectureRulesTest.kt")

# 4. Optional Persian RTL / MIUI UI Helpers
if ($IncludeUiHelpers) {
    Copy-TemplateWithPackage (Join-Path $RepoRoot "templates\ui\ForceDarkGuard.kt") (Join-Path $MainJavaDir "utils\ForceDarkGuard.kt")
    Copy-TemplateWithPackage (Join-Path $RepoRoot "templates\ui\PersianLocaleHelper.kt") (Join-Path $MainJavaDir "utils\PersianLocaleHelper.kt")
    Copy-TemplateWithPackage (Join-Path $RepoRoot "templates\ui\RtlMotionDirection.kt") (Join-Path $MainJavaDir "domain\motion\RtlMotionDirection.kt")
    Copy-TemplateWithPackage (Join-Path $RepoRoot "templates\ui\RtlMotionSpec.kt") (Join-Path $MainJavaDir "presentation\ui\motion\RtlMotionSpec.kt")
}

# 5. Optional Detekt config
if ($IncludeDetekt) {
    $DetektDest = Join-Path $TargetRoot "config\detekt\detekt.yml"
    New-Item -ItemType Directory -Path (Split-Path -Parent $DetektDest) -Force | Out-Null
    Copy-Item -Path (Join-Path $RepoRoot "detekt\detekt.yml") -Destination $DetektDest -Force
    Write-Host "  [+] Imported: $DetektDest" -ForegroundColor Green
}

Write-Host "`nDone! Run '.\gradlew.bat :app:testDebugUnitTest --no-daemon' in $TargetRoot to verify the Architecture Gate." -ForegroundColor Yellow
Write-Host "Reminder: Exclude AGENTS.md before packaging source code for external client handover." -ForegroundColor DarkGray
