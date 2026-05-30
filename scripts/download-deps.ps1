$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"

$root = Split-Path -Parent $PSScriptRoot
$lib = Join-Path $root "lib"
New-Item -ItemType Directory -Force -Path $lib | Out-Null

$javaFxVersion = "25.0.1"
$postgresVersion = "42.7.7"

$downloads = @(
    @{
        File = "javafx-base-$javaFxVersion-win.jar"
        Url = "https://repo1.maven.org/maven2/org/openjfx/javafx-base/$javaFxVersion/javafx-base-$javaFxVersion-win.jar"
    },
    @{
        File = "javafx-graphics-$javaFxVersion-win.jar"
        Url = "https://repo1.maven.org/maven2/org/openjfx/javafx-graphics/$javaFxVersion/javafx-graphics-$javaFxVersion-win.jar"
    },
    @{
        File = "javafx-controls-$javaFxVersion-win.jar"
        Url = "https://repo1.maven.org/maven2/org/openjfx/javafx-controls/$javaFxVersion/javafx-controls-$javaFxVersion-win.jar"
    },
    @{
        File = "javafx-fxml-$javaFxVersion-win.jar"
        Url = "https://repo1.maven.org/maven2/org/openjfx/javafx-fxml/$javaFxVersion/javafx-fxml-$javaFxVersion-win.jar"
    },
    @{
        File = "postgresql-$postgresVersion.jar"
        Url = "https://repo1.maven.org/maven2/org/postgresql/postgresql/$postgresVersion/postgresql-$postgresVersion.jar"
    }
)

foreach ($download in $downloads) {
    $target = Join-Path $lib $download.File
    if (Test-Path $target) {
        continue
    }

    Write-Host "Downloading $($download.File)"
    Invoke-WebRequest -Uri $download.Url -OutFile $target -UseBasicParsing
}

Write-Host "Dependencies are ready in $lib"
