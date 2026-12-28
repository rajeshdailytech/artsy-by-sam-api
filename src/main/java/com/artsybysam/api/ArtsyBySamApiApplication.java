package com.artsybysam.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class ArtsyBySamApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ArtsyBySamApiApplication.class, args);
    }
}
