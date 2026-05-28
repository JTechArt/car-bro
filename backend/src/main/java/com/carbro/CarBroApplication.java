package com.carbro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CarBroApplication {
    public static void main(String[] args) {
        SpringApplication.run(CarBroApplication.class, args);
    }
}
