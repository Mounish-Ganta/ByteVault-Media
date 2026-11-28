#!/usr/bin/env bash
echo "Starting PRODUCT-SERVICE Cluster (Port 8081 & Port 8085)..."
mvn spring-boot:run -Dspring-boot.run.profiles=node1 &
PID1=$!
sleep 4
mvn spring-boot:run -Dspring-boot.run.profiles=node2 &
PID2=$!
echo "Instance 1 (PID $PID1, Port 8081) and Instance 2 (PID $PID2, Port 8085) started."
echo "Both registered with Eureka under service PRODUCT-SERVICE for client-side load balancing."
wait
