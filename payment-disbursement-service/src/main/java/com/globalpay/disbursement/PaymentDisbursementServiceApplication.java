package com.globalpay.disbursement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class PaymentDisbursementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentDisbursementServiceApplication.class, args);
    }
}

