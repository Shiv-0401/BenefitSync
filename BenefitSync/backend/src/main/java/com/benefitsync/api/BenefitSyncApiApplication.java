package com.benefitsync.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BenefitSyncApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(BenefitSyncApiApplication.class, args);
    }
}
