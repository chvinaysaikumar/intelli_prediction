package com.intellipredict;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * IntelliPredict - AI-Powered Predictive Maintenance Platform
 * Main Application Entry Point
 */
@SpringBootApplication
@EnableAsync
public class IntelliPredictApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntelliPredictApplication.class, args);
        System.out.println("\n" +
                "===========================================\n" +
                "  IntelliPredict Backend Service Started  \n" +
                "  Port: 8080                              \n" +
                "  API Docs: http://localhost:8080/api/v1  \n" +
                "===========================================\n");
    }
}