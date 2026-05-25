package com.diegopires.core_banking_api.consumer;

import com.diegopires.core_banking_api.audit.AuditService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumer que escuta TODOS os topics e salva no audit log.
 * Em produção, isso poderia ser um microsserviço separado.
 * 
 * Fluxo:
 * Kafka (topic: pix-transfer) → AuditConsumer → salva no audit_logs
 */
@Component
public class AuditConsumer {

    private final AuditService auditService;

    public AuditConsumer(AuditService auditService) {
        this.auditService = auditService;
    }

    /**
     * Escuta o topic "pix-transfer".
     * Toda mensagem publicada nesse topic chega aqui automaticamente.
     */
    @KafkaListener(topics = "pix-transfer", groupId = "audit-group")
    public void handlePixTransfer(String message) {
        System.out.println("[AuditConsumer] PIX event received: " + message);

        auditService.log("PIX_EVENT_CONSUMED", "KafkaEvent", "pix-transfer", "kafka-consumer", message);
    }

    /**
     * Escuta o topic "account-events".
     */
    @KafkaListener(topics = "account-events", groupId = "audit-group")
    public void handleAccountEvent(String message) {
        System.out.println("[AuditConsumer] Account event received: " + message);

        auditService.log("ACCOUNT_EVENT_CONSUMED", "KafkaEvent", "account-events", "kafka-consumer", message);
    }
}
