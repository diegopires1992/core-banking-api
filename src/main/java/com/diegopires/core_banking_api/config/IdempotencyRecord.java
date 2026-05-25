package com.diegopires.core_banking_api.config;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Armazena as Idempotency-Keys já processadas.
 * Se a mesma key chegar de novo, retorna a resposta salva sem reprocessar.
 */
@Entity
@Table(name = "idempotency_keys")
public class IdempotencyRecord {

    @Id
    @Column(nullable = false, unique = true)
    private String idempotencyKey;

    // Resposta JSON salva para retornar em caso de duplicata
    @Column(nullable = false, columnDefinition = "TEXT")
    private String responseBody;

    @Column(nullable = false)
    private int responseStatus;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public IdempotencyRecord() {}

    public IdempotencyRecord(String idempotencyKey, String responseBody, int responseStatus) {
        this.idempotencyKey = idempotencyKey;
        this.responseBody = responseBody;
        this.responseStatus = responseStatus;
    }

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }

    public String getResponseBody() { return responseBody; }
    public void setResponseBody(String responseBody) { this.responseBody = responseBody; }

    public int getResponseStatus() { return responseStatus; }
    public void setResponseStatus(int responseStatus) { this.responseStatus = responseStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
