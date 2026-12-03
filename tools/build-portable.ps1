# ElTyping: Windows x64 portable image and ZIP from the current checkout.
# Usage from repository root: powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\build-portable.ps1
# Requires Windows x64, JDK 21, and Internet connection for uncached Gradle dependencies.

param(
    [string]$Version = '0.1.0'
)

$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

function Fail([string]$Message) {
    throw "[ElTyping portable] $Message"
}

function Invoke-Checked([string]$Executable, [string[]]$Arguments) {
    & $Executable @Arguments
    if ($LASTEXITCODE -ne 0) {
        Fail "Command failed (exit code $LASTEXITCODE): $Executable"
    }
}

if ($env:OS -ne 'Windows_NT') {
    Fail 'Run this script on Windows (jpackage produces Windows EXE only on Windows).'
}
if (-not [Environment]::Is64BitOperatingSystem) {
    Fail 'Windows x64 is required for the bundled Tolk DLL.'
}
if ($Version -notmatch '^\d+\.\d+\.\d+$') {
    Fail 'Use numeric version X.Y.Z, e.g. 0.1.0.'
}

$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$gradlew = Join-Path $root 'gradlew.bat'
if (-not (Test-Path -LiteralPath $gradlew)) {
    Fail "gradlew.bat not found at $root. Copy tools/ into the root of the ElTyping repository."
}

# Find a suitable JDK even when this PowerShell session starts with Java 8.
$jdkCandidates = New-Object 'System.Collections.Generic.List[string]'
if ($env:JAVA_HOME) { $jdkCandidates.Add($env:JAVA_HOME) }
$jdkDir = Join-Path $HOME '.jdks'
if (Test-Path -LiteralPath $jdkDir) {
    foreach ($item in (Get-ChildItem -LiteralPath $jdkDir -Directory)) {
        if ($item.Name -match '21') { $jdkCandidates.Add($item.FullName) }
    }
}
$pathJpackage = Get-Command 'jpackage.exe' -ErrorAction SilentlyContinue
if ($pathJpackage) {
    $jdkCandidates.Add((Split-Path (Split-Path $pathJpackage.Source -Parent) -Parent))
}

$jdk = $null
foreach ($candidate in $jdkCandidates) {
    $java = Join-Path $candidate 'bin\java.exe'
    $jpackage = Join-Path $candidate 'bin\jpackage.exe'
    if (-not (Test-Path -LiteralPath $java) -or -not (Test-Path -LiteralPath $jpackage)) {
        continue
    }
    $versionLines = & $java --version 2>&1
    if ($LASTEXITCODE -eq 0 -and (($versionLines -join ' ') -match '(?:openjdk|java) 21(?:\.|\s)')) {
        $jdk = $candidate
        break
    }
}
if (-not $jdk) {
    Fail 'JDK 21 with jpackage.exe not found. Set JAVA_HOME to JDK 21 (for example $HOME\.jdks\ms-21.0.12.1).'
}

$env:JAVA_HOME = $jdk
$env:Path = (Join-Path $jdk 'bin') + [IO.Path]::PathSeparator + $env:Path
Write-Host "Using JDK: $jdk"

$nativeDir = Join-Path $root 'core\native\windows-x64'
foreach ($dll in @('Tolk.dll', 'nvdaControllerClient64.dll')) {
    if (-not (Test-Path -LiteralPath (Join-Path $nativeDir $dll))) {
        Fail "Required native DLL not found: $nativeDir\$dll"
    }
}

Push-Location $root
try {
    Write-Host 'Building and testing ElTyping, then creating the Gradle application distribution...'
    Invoke-Checked $gradlew @('clean', 'build', ':app:installDist', '--no-daemon')

    $libDir = Join-Path $root 'app\build\install\app\lib'
    if (-not (Test-Path -LiteralPath $libDir)) {
        Fail "Gradle distribution library directory not found: $libDir"
    }

    $stage = Join-Path $root 'build\portable-stage'
    $output = Join-Path $root 'dist'
    $image = Join-Path $output 'ElTyping'
    $zip = Join-Path $output ("ElTyping-$Version-alpha-windows-x64.zip")

    if (Test-Path -LiteralPath $stage) { Remove-Item -LiteralPath $stage -Recurse -Force }
    if (Test-Path -LiteralPath $image) { Remove-Item -LiteralPath $image -Recurse -Force }
    New-Item -ItemType Directory -Path $stage, (Join-Path $stage 'native'), (Join-Path $stage 'licenses'), $output -Force | Out-Null

    $jars = @(Get-ChildItem -LiteralPath $libDir -File -Filter '*.jar')
    if ($jars.Count -lt 3) { Fail 'Gradle installDist does not contain the expected Java libraries.' }
    foreach ($jarFile in $jars) {
        Copy-Item -LiteralPath $jarFile.FullName -Destination (Join-Path $stage $jarFile.Name) -Force
    }
    if (-not (Test-Path -LiteralPath (Join-Path $stage 'app.jar'))) {
        Fail 'app.jar is missing from installDist; inspect app/build.gradle.kts and Gradle output.'
    }
    if (-not (Test-Path -LiteralPath (Join-Path $stage 'Tolk.jar'))) {
        Fail 'Tolk.jar is missing from Gradle application distribution.'
    }
    $javafxWindows = @(Get-ChildItem -LiteralPath $stage -File -Filter 'javafx-graphics-*-win.jar')
    if ($javafxWindows.Count -eq 0) {
        Fail 'Windows JavaFX graphics JAR missing. Run Gradle on Windows x64, not under WSL/Linux.'
    }

    Copy-Item -LiteralPath (Join-Path $nativeDir 'Tolk.dll') -Destination (Join-Path $stage 'native')
    Copy-Item -LiteralPath (Join-Path $nativeDir 'nvdaControllerClient64.dll') -Destination (Join-Path $stage 'native')
    $licenseDir = Join-Path $root 'core\libs\licenses'
    if (Test-Path -LiteralPath $licenseDir) {
        Copy-Item -Path (Join-Path $licenseDir '*.txt') -Destination (Join-Path $stage 'licenses')
    }

    Write-Host 'Creating portable Windows app-image with jpackage...'
    # The dollar sign is intentional: jpackage expands $APPDIR when the EXE starts.
    $nativeJavaOption = '-Djava.library.path=$APPDIR/native'
    Invoke-Checked (Join-Path $jdk 'bin\jpackage.exe') @(
        '--type', 'app-image',
        '--name', 'ElTyping',
        '--app-version', $Version,
        '--vendor', 'ElTyping',
        '--description', 'Accessible typing trainer for blind and low-vision users',
        '--input', $stage,
        '--dest', $output,
        '--main-jar', 'app.jar',
        '--main-class', 'ru.eltyping.app.Launcher',
        '--java-options', '-Dfile.encoding=UTF-8',
        '--java-options', '-Deltyping.tolk=true',
        '--java-options', $nativeJavaOption
    )

    $exe = Join-Path $image 'ElTyping.exe'
    if (-not (Test-Path -LiteralPath $exe)) {
        Fail "jpackage did not produce expected launcher $exe"
    }
    foreach ($dll in @('Tolk.dll', 'nvdaControllerClient64.dll')) {
        if (-not (Test-Path -LiteralPath (Join-Path $image "app\native\$dll"))) {
            Fail "Packaged native dependency is missing: $dll"
        }
        # Tolk dynamically finds NVDA support DLLs via Windows DLL search rules;
        # place both beside the Windows launcher as well as in java.library.path.
        Copy-Item -LiteralPath (Join-Path $nativeDir $dll) -Destination $image -Force
    }
    if (-not (Test-Path -LiteralPath (Join-Path $image 'runtime\bin\java.dll'))) {
        Fail 'Bundled Windows Java runtime appears to be missing.'
    }

    $guide = @'
ElTyping — тестовая версия для Windows x64

Инструкция по запуску

1. Распакуйте ZIP-архив целиком в любую удобную папку. Не запускайте программу непосредственно из архива.
2. Откройте папку `ElTyping`.
3. Запустите файл `ElTyping.exe`. Устанавливать Java, Git или дополнительные инструменты не требуется.
4. Для проверки речевого сопровождения запустите поддерживаемую программу экранного доступа, например NVDA.

Особенности текущей версии

На данном этапе приложение является прототипом и имеет следующие ограничения:

- Вход по электронной почте и коду подтверждения работает в демонстрационном режиме.
- Результаты упражнений, данные профиля и настройки не сохраняются после закрытия и повторного запуска программы.
- Полноценный структурированный учебный курс пока не реализован. Имеющиеся упражнения используются для демонстрации и тестирования функциональности.


Важные замечания

Не перемещайте файл `ElTyping.exe` отдельно от остальных файлов программы.

Для корректной работы необходимы папки `app/` и `runtime/`, а также входящие в комплект библиотеки Tolk. Рекомендуется сохранять исходную структуру папки `ElTyping`.
'@
    # Save the Russian README explicitly as UTF-8 with BOM.
    $readmePath = Join-Path $image 'README_FOR_TESTERS.txt'
    $utf8WithBom = New-Object System.Text.UTF8Encoding($true)

    [System.IO.File]::WriteAllText(
        $readmePath,
        $guide,
        $utf8WithBom
    )

    Write-Host 'Russian README created (UTF-8 with BOM).'

    if (Test-Path -LiteralPath $zip) { Remove-Item -LiteralPath $zip -Force }
    Write-Host 'Packing the complete portable app image into ZIP...'
    Compress-Archive -Path $image -DestinationPath $zip -CompressionLevel Optimal -Force
    Write-Host ''
    Write-Host 'SUCCESS: portable application and ZIP created.' -ForegroundColor Green
    Write-Host "Executable: $exe"
    Write-Host "ZIP to share with teachers: $zip"
    Write-Host 'NOTE: Test ElTyping.exe on Windows before sharing the ZIP.'
} finally {
    Pop-Location
}
