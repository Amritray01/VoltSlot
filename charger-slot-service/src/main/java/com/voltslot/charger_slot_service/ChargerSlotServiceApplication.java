package com.voltslot.charger_slot_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ChargerSlotServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChargerSlotServiceApplication.class, args);
    }
}
