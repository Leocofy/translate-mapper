package com.felix.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.felix.translate.autoconfigure.EnableTranslateMapper;

@SpringBootApplication
@EnableTranslateMapper
public class ExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExampleApplication.class, args);
    }

}
