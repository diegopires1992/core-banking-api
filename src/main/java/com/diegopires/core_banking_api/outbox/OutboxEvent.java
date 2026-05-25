package com.diegopires.core_banking_api.outbox;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Tabela Outbox — armazena eventos que precisam ser publicados no Kafka.
 * Garante que o evento só é publicado se a operação de negócio foi salva.
 * 
 * Fluxo:
 * 1. Service salva dados + OutboxEvent na MESMA transação SQL
 * 2. OutboxPublisher (scheduler) lê eventos PENDING e publica no Kafka
 * 3. Após publicar com sucesso, marca como SENT
 */
@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome do topic Kafka (ex: "pix-transfer", "account-events")
    @Column(nullable = false)
    private String topic;

    // Tipo do evento (ex: "PIX_COMPLETED", "ACCOUNT_CREATED")
    @Column(nullable = false)
    private String eventType;

    // Chave para particionamento no Kafka (ex: accountNumber)
    @Column(nullable = false)
    private String aggregateId;

    // Payload JSON do evento
    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    // PENDING → SENT → FAILED
    @Column(nullable = false)
    private String status = "PENDING";

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime sentAt;

    public OutboxEvent() {}

    public OutboxEvent(String topic, String eventType, String aggregateId, String payload) {
        this.topic = topic;
        this.eventType = eventType;
        this.aggregateId = aggregateId;
        this.payload = payload;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getAggregateId() { return aggregateId; }
    public void setAggregateId(String aggregateId) { this.aggregateId = aggregateId; }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
}
