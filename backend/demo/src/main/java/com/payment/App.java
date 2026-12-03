package com.payment;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class App implements CommandLineRunner{
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }

    public void run(String... args){
        System.out.println("Server running on 8080...");
    }
}