# HotelOS Spring Boot Multi-Module Service Launcher
# This script starts the API Gateway and all 4 microservices.

Write-Host "==================================================" -ForegroundColor Cyan
Write-Host "             HotelOS Service Launcher" -ForegroundColor Cyan
Write-Host "==================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "[1/6] RabbitMQ Broker va DB..." -ForegroundColor Green
Write-Host "Iltimos, Docker Desktop ishlayotganligini tekshiring." -ForegroundColor Yellow
docker compose up -d

Write-Host ""
Write-Host "[2/6] Loyihani Gradle orqali yig'ish..." -ForegroundColor Green
# Compile projects and build executable jars
.\gradlew.bat build -x test

Write-Host ""
Write-Host "[3/6] Mikroservislarni ishga tushirish..." -ForegroundColor Green

# Start Gateway
Write-Host "--> API Gateway (Port 8080) boshlanmoqda..." -ForegroundColor Gray
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'Starting API Gateway (Port 8080)...' -ForegroundColor Green; .\gradlew.bat :api-gateway:bootRun" -Title "API Gateway (8080)"

# Start Reception
Write-Host "--> Reception Service (Port 8081) boshlanmoqda..." -ForegroundColor Gray
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'Starting Reception Service (Port 8081)...' -ForegroundColor Green; .\gradlew.bat :reception-service:bootRun" -Title "Reception Service (8081)"

# Start Housekeeping
Write-Host "--> Housekeeping Service (Port 8082) boshlanmoqda..." -ForegroundColor Gray
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'Starting Housekeeping Service (Port 8082)...' -ForegroundColor Green; .\gradlew.bat :housekeeping-service:bootRun" -Title "Housekeeping Service (8082)"

# Start Room Service
Write-Host "--> Room Service (Port 8083) boshlanmoqda..." -ForegroundColor Gray
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'Starting Room Service (Port 8083)...' -ForegroundColor Green; .\gradlew.bat :room-service:bootRun" -Title "Room Service (8083)"

# Start Maintenance
Write-Host "--> Maintenance Service (Port 8084) boshlanmoqda..." -ForegroundColor Gray
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'Starting Maintenance Service (Port 8084)...' -ForegroundColor Green; .\gradlew.bat :maintenance-service:bootRun" -Title "Maintenance Service (8084)"

Write-Host ""
Write-Host "==================================================" -ForegroundColor Green
Write-Host "Barcha servislar ishga tushirildi!" -ForegroundColor Green
Write-Host "Swagger UI Gateway: http://localhost:8080/swagger-ui/index.html" -ForegroundColor Yellow
Write-Host "==================================================" -ForegroundColor Green
