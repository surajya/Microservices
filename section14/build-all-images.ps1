
# ==========================================
# Build Docker Images for All Microservices
# Using Maven + Jib
# ==========================================

$ErrorActionPreference = "Stop"

# Docker Hub username
$DockerUser = "suraj338"

# Common Docker image tag
$Tag = "s14"

# All microservices
$Services = @(
    @{ Name = "configserver";  Folder = "configserver" }
    @{ Name = "eurekaserver";  Folder = "eurekaserver" }
    @{ Name = "accounts";      Folder = "accounts" }
    @{ Name = "loans";         Folder = "loans" }
    @{ Name = "cards";         Folder = "cards" }
    @{ Name = "messages";      Folder = "messages" }
    @{ Name = "gatewayserver"; Folder = "gatewayserver" }
)

# Get root directory where this script exists
$RootDir = $PSScriptRoot

Write-Host "`n====================================" -ForegroundColor Cyan
Write-Host " Starting Docker Image Build" -ForegroundColor Cyan
Write-Host "====================================`n" -ForegroundColor Cyan

# Check Docker
docker info *> $null

if ($LASTEXITCODE -ne 0) {
    Write-Host "Docker is not running. Please start Docker Desktop." -ForegroundColor Red
    exit 1
}

$Successful = @()
$Failed = @()

foreach ($Service in $Services) {

    $ServiceName = $Service.Name
    $ServicePath = Join-Path $RootDir $Service.Folder
    $Image = "${DockerUser}/${ServiceName}:${Tag}"

    Write-Host "`n------------------------------------" -ForegroundColor Yellow
    Write-Host "Building: $ServiceName" -ForegroundColor Yellow
    Write-Host "Docker Image: $Image" -ForegroundColor Green
    Write-Host "------------------------------------" -ForegroundColor Yellow

    if (!(Test-Path (Join-Path $ServicePath "pom.xml"))) {
        Write-Host "pom.xml not found: $ServicePath" -ForegroundColor Red
        $Failed += $ServiceName
        break
    }

    Push-Location $ServicePath

    try {
        mvn -B -DskipTests compile jib:dockerBuild "-Dimage=$Image"

        if ($LASTEXITCODE -ne 0) {
            throw "Maven/Jib build failed for $ServiceName"
        }

        $Successful += $ServiceName
        Write-Host "SUCCESS: $ServiceName" -ForegroundColor Green
    }
    catch {
        $Failed += $ServiceName
        Write-Host "FAILED: $ServiceName" -ForegroundColor Red
        Write-Host $_.Exception.Message -ForegroundColor Red
        Pop-Location
        break
    }

    Pop-Location
}

Write-Host "`n====================================" -ForegroundColor Cyan
Write-Host " BUILD SUMMARY" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan

Write-Host "`nSuccessful Services:" -ForegroundColor Green
$Successful | ForEach-Object { Write-Host "  + $_" }

Write-Host "`nFailed Services:" -ForegroundColor Red
$Failed | ForEach-Object { Write-Host "  - $_" }

if ($Failed.Count -gt 0 -or $Successful.Count -ne $Services.Count) {
    Write-Host "`nBuild process was not completed successfully." -ForegroundColor Red
    exit 1
}

Write-Host "`nAll Docker images built successfully!" -ForegroundColor Green
