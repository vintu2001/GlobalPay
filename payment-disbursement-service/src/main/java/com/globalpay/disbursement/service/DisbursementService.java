package com.globalpay.disbursement.service;

import com.globalpay.disbursement.model.Disbursement;
import com.globalpay.disbursement.repository.DisbursementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DisbursementService {

    private static final Logger logger = LoggerFactory.getLogger(DisbursementService.class);

    @Autowired
    private DisbursementRepository disbursementRepository;

    @KafkaListener(topics = "disbursement-requests", groupId = "disbursement-service-group")
    @Transactional
    public void processDisbursementRequest(Object disbursementRequest) {
        logger.info("Received disbursement request: {}", disbursementRequest);
        
        // Process disbursement logic here
        Disbursement disbursement = new Disbursement();
        disbursement.setDisbursementId(UUID.randomUUID().toString());
        disbursement.setStatus("PROCESSING");
        disbursement.setProcessedAt(LocalDateTime.now());
        
        disbursementRepository.save(disbursement);
        logger.info("Disbursement processed: {}", disbursement.getDisbursementId());
    }
}

