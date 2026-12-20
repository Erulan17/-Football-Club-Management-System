package com.footballclub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. @SpringBootApplication turns on component scanning for this package and all
 * sub-packages, so every @Controller, @Service and repository is found and created by the
 * Spring IoC container automatically.
 */
@SpringBootApplication
public class FootballClubApplication {

    public static void main(String[] args) {
        SpringApplication.run(FootballClubApplication.class, args);
    }
}
