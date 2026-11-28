@echo off
echo ========================================================
echo Starting PRODUCT-SERVICE Load-Balanced Cluster
echo ========================================================
echo Starting Instance 1 on Port 8081...
start "PRODUCT-SERVICE Node 1 (8081)" cmd /k "mvn spring-boot:run -Dspring-boot.run.profiles=node1"

timeout /t 5

echo Starting Instance 2 on Port 8085...
start "PRODUCT-SERVICE Node 2 (8085)" cmd /k "mvn spring-boot:run -Dspring-boot.run.profiles=node2"

echo.
echo Both instances launched! Registered under Eureka service ID: PRODUCT-SERVICE
echo Spring Cloud Gateway (Port 8080) and OpenFeign will now round-robin load balance requests!
echo ========================================================
pause
