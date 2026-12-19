package com.instantfoods;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InstantFoodsApplication {

    public static void main(String[] args) {
        SpringApplication.run(InstantFoodsApplication.class, args);
    }
}
