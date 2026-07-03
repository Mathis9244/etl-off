# Lance l'import CSV
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

$javaVersion = (cmd /c "java -version 2>&1") | Select-Object -First 1
Write-Host "Java : $javaVersion"
Write-Host "Demarrage import ETL..."
& .\mvnw.cmd spring-boot:run -DskipTests "-Dspring-boot.run.arguments=--etl.run=true"
