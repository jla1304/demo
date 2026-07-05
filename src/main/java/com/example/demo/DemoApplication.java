package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(PersonRepository repo) {
        return args -> {
            repo.save(new Person(null, "Alice", "Smith", "alice@example.com"));
            repo.save(new Person(null, "Bob", "Jones", "bob@example.com"));
            repo.save(new Person(null, "Carol", "White", "carol@example.com"));
        };
    }
}

