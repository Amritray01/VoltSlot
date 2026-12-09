package com.voltslot.session_billing_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class SessionBillingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SessionBillingServiceApplication.class, args);
    }
}
