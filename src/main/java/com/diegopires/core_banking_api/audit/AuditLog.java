package com.diegopires.core_banking_api.audit;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Registro imutável de tudo que acontece no sistema.
 * Nunca é editado ou deletado — apenas inserido.
 */
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Ação realizada: ACCOUNT_CREATED, DEPOSIT, PIX_TRANSFER, STATUS_CHANGED, etc.
    @Column(nullable = false)
    private String action;

    // Entidade afetada: Account, Transaction, PixKey
    @Column(nullable = false)
    private String entity;

    // ID da entidade afetada
    @Column(nullable = false)
    private String entityId;

    // Quem realizou a ação (futuro: userId; por agora: "system")
    @Column(nullable = false)
    private String performedBy;

    // Detalhes em JSON (dados relevantes da operação)
    @Column(columnDefinition = "TEXT")
    private String details;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public AuditLog() {}

    public AuditLog(String action, String entity, String entityId, String performedBy, String details) {
        this.action = action;
        this.entity = entity;
        this.entityId = entityId;
        this.performedBy = performedBy;
        this.details = details;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getEntity() { return entity; }
    public void setEntity(String entity) { this.entity = entity; }

    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
