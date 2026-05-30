$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "download-deps.ps1")

$src = Join-Path $root "src\main\java"
$resources = Join-Path $root "src\main\resources"
$build = Join-Path $root "build"
$classes = Join-Path $build "classes"
$sourcesFile = Join-Path $build "sources.txt"
$lib = Join-Path $root "lib"

New-Item -ItemType Directory -Force -Path $classes | Out-Null
Get-ChildItem -Path $src -Recurse -Filter "*.java" | ForEach-Object { $_.FullName } | Set-Content -Path $sourcesFile -Encoding ASCII

$javaFxJars = Get-ChildItem -Path $lib -Filter "javafx-*.jar" | ForEach-Object { $_.FullName }
$postgresJar = Get-ChildItem -Path $lib -Filter "postgresql-*.jar" | Select-Object -First 1
$modulePath = $javaFxJars -join ";"

& javac `
    --module-path $modulePath `
    --add-modules javafx.controls,javafx.fxml `
    -cp $postgresJar.FullName `
    -d $classes `
    "@$sourcesFile"

if (Test-Path $resources) {
    Copy-Item -Path (Join-Path $resources "*") -Destination $classes -Recurse -Force
}

Write-Host "Compiled successfully."
