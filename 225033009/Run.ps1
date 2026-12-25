$ErrorActionPreference = 'Stop'
$env:TAILORING_DB_PASSWORD = [Environment]::GetEnvironmentVariable('TAILORING_DB_PASSWORD','User')
if (-not $env:TAILORING_DB_PASSWORD) { throw 'Configure TAILORING_DB_PASSWORD first.' }
$jar = Join-Path $PSScriptRoot 'target\TailoringManagement-1.0-SNAPSHOT-all.jar'
if (-not (Test-Path $jar)) { throw 'Clean and Build in NetBeans first.' }
& java -jar $jar
