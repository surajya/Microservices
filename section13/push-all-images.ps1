
# ==========================================
# Push All Microservices Images to Docker Hub
# ==========================================

$DOCKER_USERNAME = "suraj338"
$TAG = "s13"

# Existing local Docker images
$IMAGES = @(
    "accounts",
    "loans",
    "cards",
    "messages",
    "configserver",
    "eurekaserver",
    "gatewayserver"
)

Write-Host "======================================" -ForegroundColor Cyan
Write-Host " Docker Hub Push Script" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan

# Check Docker availability
docker info | Out-Null

if ($LASTEXITCODE -ne 0) {
    Write-Host "Docker is not running!" -ForegroundColor Red
    exit 1
}

# Check all local images before pushing
Write-Host "`nChecking local Docker images..." -ForegroundColor Yellow

foreach ($IMAGE_NAME in $IMAGES) {

    $FULL_IMAGE = "${DOCKER_USERNAME}/${IMAGE_NAME}:${TAG}"

    docker image inspect $FULL_IMAGE | Out-Null

    if ($LASTEXITCODE -ne 0) {
        Write-Host "Image not found locally: $FULL_IMAGE" -ForegroundColor Red
        exit 1
    }

    Write-Host "Found: $FULL_IMAGE" -ForegroundColor Green
}

# Login to Docker Hub
Write-Host "`nLogging in to Docker Hub..." -ForegroundColor Yellow

docker login

if ($LASTEXITCODE -ne 0) {
    Write-Host "Docker Hub login failed!" -ForegroundColor Red
    exit 1
}

# Push all existing images
foreach ($IMAGE_NAME in $IMAGES) {

    $FULL_IMAGE = "${DOCKER_USERNAME}/${IMAGE_NAME}:${TAG}"

    Write-Host "`n--------------------------------------" -ForegroundColor Cyan
    Write-Host "Pushing: $FULL_IMAGE" -ForegroundColor Yellow
    Write-Host "--------------------------------------" -ForegroundColor Cyan

    docker push $FULL_IMAGE

    if ($LASTEXITCODE -ne 0) {
        Write-Host "Push failed: $FULL_IMAGE" -ForegroundColor Red
        exit 1
    }

    Write-Host "Successfully pushed: $FULL_IMAGE" -ForegroundColor Green
}

Write-Host "`n======================================" -ForegroundColor Green
Write-Host "All images pushed successfully!" -ForegroundColor Green
Write-Host "======================================" -ForegroundColor Green
