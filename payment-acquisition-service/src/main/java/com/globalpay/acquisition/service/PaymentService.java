package com.globalpay.acquisition.service;

import com.globalpay.acquisition.dto.PaymentRequest;
import com.globalpay.acquisition.dto.PaymentResponse;
import com.globalpay.acquisition.model.Payment;
import com.globalpay.acquisition.model.PaymentStatus;
import com.globalpay.acquisition.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    private static final String PAYMENT_EVENTS_TOPIC = "payment-events";

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PaymentVendorService paymentVendorService;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing payment request for merchant: {}", request.getMerchantId());

        // Generate unique transaction ID
        String transactionId = UUID.randomUUID().toString();

        // Create payment entity
        Payment payment = new Payment();
        payment.setTransactionId(transactionId);
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setPaymentMethodId(request.getPaymentMethodId());
        payment.setMerchantId(request.getMerchantId());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setMetadata(request.getMetadata());

        payment = paymentRepository.save(payment);

        // Process payment through vendor
        try {
            payment.setStatus(PaymentStatus.PROCESSING);
            payment = paymentRepository.save(payment);

            String vendorTransactionId = paymentVendorService.processPayment(
                request.getAmount(),
                request.getCurrency(),
                request.getPaymentMethodId()
            );

            payment.setVendorTransactionId(vendorTransactionId);
            payment.setStatus(PaymentStatus.COMPLETED);
            payment = paymentRepository.save(payment);

            // Publish payment event to Kafka
            publishPaymentEvent(payment, "PAYMENT_COMPLETED");

            logger.info("Payment processed successfully. Transaction ID: {}", transactionId);

        } catch (Exception e) {
            logger.error("Payment processing failed for transaction: {}", transactionId, e);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(e.getMessage());
            payment = paymentRepository.save(payment);

            // Publish failure event
            publishPaymentEvent(payment, "PAYMENT_FAILED");
        }

        return mapToResponse(payment);
    }

    private void publishPaymentEvent(Payment payment, String eventType) {
        try {
            PaymentEvent event = new PaymentEvent();
            event.setEventType(eventType);
            event.setTransactionId(payment.getTransactionId());
            event.setAmount(payment.getAmount());
            event.setCurrency(payment.getCurrency());
            event.setMerchantId(payment.getMerchantId());
            event.setStatus(payment.getStatus().toString());
            event.setTimestamp(java.time.Instant.now());

            kafkaTemplate.send(PAYMENT_EVENTS_TOPIC, payment.getTransactionId(), event);
            logger.info("Published payment event: {} for transaction: {}", eventType, payment.getTransactionId());
        } catch (Exception e) {
            logger.error("Failed to publish payment event for transaction: {}", payment.getTransactionId(), e);
        }
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return new PaymentResponse(
            payment.getTransactionId(),
            payment.getAmount(),
            payment.getCurrency(),
            payment.getStatus(),
            payment.getVendorTransactionId(),
            payment.getCreatedAt()
        );
    }

    public PaymentResponse getPaymentByTransactionId(String transactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
            .orElseThrow(() -> new RuntimeException("Payment not found: " + transactionId));
        return mapToResponse(payment);
    }
}

