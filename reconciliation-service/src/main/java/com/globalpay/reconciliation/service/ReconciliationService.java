package com.globalpay.reconciliation.service;

import com.globalpay.reconciliation.model.ReconciliationRecord;
import com.globalpay.reconciliation.repository.ReconciliationRecordRepository;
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
public class ReconciliationService {

    private static final Logger logger = LoggerFactory.getLogger(ReconciliationService.class);

    @Autowired
    private ReconciliationRecordRepository reconciliationRecordRepository;

    @KafkaListener(topics = "payment-events", groupId = "reconciliation-service-group")
    @Transactional
    public void processPaymentEventForReconciliation(Map<String, Object> paymentEvent) {
        logger.info("Processing payment event for reconciliation: {}", paymentEvent);

        ReconciliationRecord record = new ReconciliationRecord();
        record.setTransactionId((String) paymentEvent.get("transactionId"));
        record.setStatus((String) paymentEvent.get("status"));
        record.setReconciliationStatus("PENDING");
        
        if (paymentEvent.get("amount") != null) {
            record.setAmount(new java.math.BigDecimal(paymentEvent.get("amount").toString()));
        }
        
        record.setCurrency((String) paymentEvent.get("currency"));
        record.setReconciledAt(LocalDateTime.now());

        reconciliationRecordRepository.save(record);
        logger.info("Reconciliation record created for transaction: {}", record.getTransactionId());
    }
}

