package com.productivity.monitoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ProductivityMonitoringApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductivityMonitoringApplication.class, args);
    }
}

