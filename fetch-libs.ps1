$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$lib = Join-Path $root "lib"
New-Item -ItemType Directory -Force -Path $lib | Out-Null
$base = "https://repo.maven.apache.org/maven2"
$artifacts = @(
    @{ Path = "com/toedter/jcalendar/1.4/jcalendar-1.4.jar"; Name = "jcalendar-1.4.jar" },
    @{ Path = "org/xerial/sqlite-jdbc/3.45.3.0/sqlite-jdbc-3.45.3.0.jar"; Name = "sqlite-jdbc-3.45.3.0.jar" },
    @{ Path = "org/slf4j/slf4j-api/2.0.12/slf4j-api-2.0.12.jar"; Name = "slf4j-api-2.0.12.jar" },
    @{ Path = "org/slf4j/slf4j-simple/2.0.12/slf4j-simple-2.0.12.jar"; Name = "slf4j-simple-2.0.12.jar" },
    @{ Path = "org/mindrot/jbcrypt/0.4/jbcrypt-0.4.jar"; Name = "jbcrypt-0.4.jar" }
)
foreach ($artifact in $artifacts) {
    $destination = Join-Path $lib $artifact.Name
    if (-not (Test-Path $destination)) {
        Invoke-WebRequest -Uri "$base/$($artifact.Path)" -OutFile $destination
    }
}
Write-Host "Required libraries are available in lib."
