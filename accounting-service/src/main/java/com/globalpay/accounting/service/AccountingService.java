package com.globalpay.accounting.service;

import com.globalpay.accounting.model.AccountingEntry;
import com.globalpay.accounting.repository.AccountingEntryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class AccountingService {

    private static final Logger logger = LoggerFactory.getLogger(AccountingService.class);

    @Autowired
    private AccountingEntryRepository accountingEntryRepository;

    @KafkaListener(topics = "payment-events", groupId = "accounting-service-group")
    @Transactional
    public void processPaymentEvent(Map<String, Object> paymentEvent) {
        logger.info("Received payment event for accounting: {}", paymentEvent);

        AccountingEntry entry = new AccountingEntry();
        entry.setTransactionId((String) paymentEvent.get("transactionId"));
        entry.setEventType((String) paymentEvent.get("eventType"));
        
        if (paymentEvent.get("amount") != null) {
            entry.setAmount(new java.math.BigDecimal(paymentEvent.get("amount").toString()));
        }
        
        entry.setCurrency((String) paymentEvent.get("currency"));
        entry.setMerchantId((String) paymentEvent.get("merchantId"));
        entry.setStatus((String) paymentEvent.get("status"));
        
        if (paymentEvent.get("timestamp") != null) {
            Instant instant = Instant.parse(paymentEvent.get("timestamp").toString());
            entry.setTimestamp(LocalDateTime.ofInstant(instant, java.time.ZoneId.systemDefault()));
        }

        accountingEntryRepository.save(entry);
        logger.info("Accounting entry recorded for transaction: {}", entry.getTransactionId());
    }
}

