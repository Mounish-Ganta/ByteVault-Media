package com.bytevault.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * ByteVault Media - Eureka Discovery Server
 * Enterprise Service Registry for Digital Asset Rights & Marketplace Delivery Engine
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
        System.out.println(">>> [ByteVault] Eureka Discovery Server initialized on port 8761");
    }
}
