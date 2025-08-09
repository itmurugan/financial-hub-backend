package com.financialhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class FinancialHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinancialHubApplication.class, args);
    }
}