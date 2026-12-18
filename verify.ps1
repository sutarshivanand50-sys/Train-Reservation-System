$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$required = @(
    "lib\jcalendar-1.4.jar",
    "lib\sqlite-jdbc-3.45.3.0.jar",
    "lib\slf4j-api-2.0.12.jar",
    "lib\slf4j-simple-2.0.12.jar",
    "lib\jbcrypt-0.4.jar"
)
foreach ($file in $required) {
    if (-not (Test-Path $file)) {
        throw "Missing $file. Run fetch-libs.ps1 first."
    }
}

$classes = "target\verify\classes"
New-Item -ItemType Directory -Force -Path $classes | Out-Null
$sources = @(Get-ChildItem "src\Railway" -Filter "*.java" | ForEach-Object { $_.FullName })
$sources += (Get-Item "test\Railway\DatabaseSmokeTest.java").FullName
$classpath = "lib\*"
& javac -encoding UTF-8 -cp $classpath -d $classes $sources
if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed."
}

$database = (Join-Path $PSScriptRoot "target\verify\railway-verification.db").Replace("\", "/")
& java "-Drailway.db.url=jdbc:sqlite:$database" -cp "$classes;lib\*" Railway.DatabaseSmokeTest
if ($LASTEXITCODE -ne 0) {
    throw "Database smoke tests failed."
}
