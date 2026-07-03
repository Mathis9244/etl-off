# Lance l'API REST sur http://localhost:8080
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

function Stop-PortListener {
    param([int]$Port)
    $connections = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue
    foreach ($conn in $connections) {
        $proc = Get-Process -Id $conn.OwningProcess -ErrorAction SilentlyContinue
        if ($proc) {
            Write-Host "Port $Port occupe par $($proc.ProcessName) (PID $($proc.Id)) -> arret..."
            Stop-Process -Id $proc.Id -Force
        }
    }
    Start-Sleep -Seconds 2
}

$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

Stop-PortListener -Port 8080

$javaVersion = (cmd /c "java -version 2>&1") | Select-Object -First 1
Write-Host "Java : $javaVersion"
Write-Host "Demarrage API sur http://localhost:8080 ..."
& .\mvnw.cmd spring-boot:run -DskipTests
