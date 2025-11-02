package com.oreo.insight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class OreoInsightApplication {
    public static void main(String[] args) {
        SpringApplication.run(OreoInsightApplication.class, args);
    }
}
