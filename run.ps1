$ErrorActionPreference = "Stop"

$root = $PSScriptRoot
& (Join-Path $root "scripts\compile.ps1")

$lib = Join-Path $root "lib"
$classes = Join-Path $root "build\classes"
$javaFxJars = Get-ChildItem -Path $lib -Filter "javafx-*.jar" | ForEach-Object { $_.FullName }
$postgresJar = Get-ChildItem -Path $lib -Filter "postgresql-*.jar" | Select-Object -First 1
$modulePath = $javaFxJars -join ";"
$classpath = "$classes;$($postgresJar.FullName)"

Push-Location $root
try {
    & java `
        --module-path $modulePath `
        --add-modules javafx.controls,javafx.fxml `
        -cp $classpath `
        studentrecords.MainApp
} finally {
    Pop-Location
}
