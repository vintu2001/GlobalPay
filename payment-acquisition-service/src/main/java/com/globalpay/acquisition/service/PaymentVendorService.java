package com.globalpay.acquisition.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentVendorService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentVendorService.class);

    @Value("${payment.vendor.api-key}")
    private String apiKey;

    @Value("${payment.vendor.base-url}")
    private String baseUrl;

    private final RestTemplate restTemplate;

    public PaymentVendorService() {
        this.restTemplate = new RestTemplate();
    }

    public String processPayment(BigDecimal amount, String currency, String paymentMethodId) {
        logger.info("Processing payment through vendor: amount={}, currency={}, paymentMethodId={}", 
                   amount, currency, paymentMethodId);

        try {
            // Prepare request
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Content-Type", "application/x-www-form-urlencoded");

            Map<String, String> params = new HashMap<>();
            params.put("amount", String.valueOf(amount.multiply(BigDecimal.valueOf(100)).intValue()));
            params.put("currency", currency.toLowerCase());
            params.put("payment_method", paymentMethodId);
            params.put("confirm", "true");

            // In a real implementation, this would make an actual API call
            // For mock purposes, we'll simulate a successful response
            logger.info("Mock payment vendor API call to: {}/charges", baseUrl);
            
            // Simulate vendor transaction ID
            String vendorTransactionId = "ch_" + System.currentTimeMillis();
            
            logger.info("Payment processed successfully by vendor. Transaction ID: {}", vendorTransactionId);
            return vendorTransactionId;

        } catch (Exception e) {
            logger.error("Error processing payment through vendor", e);
            throw new RuntimeException("Payment vendor processing failed: " + e.getMessage());
        }
    }
}

