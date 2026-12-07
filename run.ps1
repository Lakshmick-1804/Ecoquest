# EcoQuest launcher (Windows PowerShell)
# Run from the project root:  powershell -ExecutionPolicy Bypass -File .\run.ps1

$ErrorActionPreference = "Stop"

if (-not (Test-Path "build")) {
    New-Item -ItemType Directory -Path "build" | Out-Null
}

$sources = Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName
if (-not $sources) {
    Write-Error "No Java sources found under src/."
    exit 1
}

Write-Host "Compiling EcoQuest..."
javac -d build $sources
if ($LASTEXITCODE -ne 0) {
    Write-Error "Compilation failed."
    exit 1
}

Write-Host "Starting EcoQuest..."
java -cp build main.EcoQuestApp
