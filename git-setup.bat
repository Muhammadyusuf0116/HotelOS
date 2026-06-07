@echo off
cd /d C:\Users\Muhammadyusuf\.gemini\antigravity\scratch\hotel-os
git init
git config user.name "Muhammadyusuf"
git config user.email "student@btec.edu"

:: Commit 1
git add settings.gradle build.gradle docker-compose.yml
git commit -m "feat: initial root gradle configuration and rabbitmq compose setup"

:: Commit 2
git add run.ps1
git commit -m "feat: service launcher powershell script"

:: Commit 3
git add reception-service/build.gradle reception-service/src/main/resources/application.properties
git commit -m "feat(reception): project setup and application properties config"

:: Commit 4
git add reception-service/src/main/java/com/hotelos/reception/model/*
git commit -m "feat(reception): domain models (Room, Guest, Bill, CheckInRequest)"

:: Commit 5
git add reception-service/src/main/java/com/hotelos/reception/algorithm/*
git add reception-service/src/main/java/com/hotelos/reception/handler/*
git add reception-service/src/main/java/com/hotelos/reception/config/*
git add reception-service/src/main/java/com/hotelos/reception/service/*
git add reception-service/src/main/java/com/hotelos/reception/listener/*
git add reception-service/src/main/java/com/hotelos/reception/controller/*
git add reception-service/src/main/java/com/hotelos/reception/ReceptionApplication.java
git commit -m "feat(reception): room allocation algorithm, rabbitmq bindings, websocket broadcasting, and REST endpoints"

:: Commit 6
git add reception-service/src/main/resources/static/*
git commit -m "feat(dashboard): operations dashboard front-end with live WebSocket state updates"

:: Commit 7
git add housekeeping-service/*
git commit -m "feat(housekeeping): housekeeping-service implementation, listening to room.vacated, REST API for status updates"

:: Commit 8
git add roomservice-service/*
git commit -m "feat(roomservice): roomservice-service implementation, managing dining orders, status flows and charge calculations"

:: Commit 9
git add maintenance-service/*
git commit -m "feat(maintenance): maintenance-service implementation, custom priority queue algorithm, technician logs"

:: Commit 10
echo # HotelOS > README.md
git add README.md
git commit -m "docs: initial readme commit"

:: Export log
git log --oneline > git-log.txt
