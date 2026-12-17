package com.example.ticketsystemplus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class TicketSystemPlusApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketSystemPlusApplication.class, args);
    }

}
