package com.filespace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FilespaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FilespaceApplication.class, args);
    }
}
