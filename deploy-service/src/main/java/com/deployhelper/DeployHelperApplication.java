package com.deployhelper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class DeployHelperApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeployHelperApplication.class, args);
    }
}