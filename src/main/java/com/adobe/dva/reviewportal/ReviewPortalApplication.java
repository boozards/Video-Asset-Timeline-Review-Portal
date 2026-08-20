package com.adobe.dva.reviewportal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ReviewPortalApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReviewPortalApplication.class, args);
    }
}
