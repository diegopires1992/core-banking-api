package com.diegopires.core_banking_api.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Busca logs por entidade e ID (ex: "todos os eventos da conta 1")
    List<AuditLog> findByEntityAndEntityIdOrderByCreatedAtDesc(String entity, String entityId);

    // Busca logs por ação (ex: "todas as transferências PIX")
    List<AuditLog> findByActionOrderByCreatedAtDesc(String action);

    // Busca todos ordenados por data
    List<AuditLog> findAllByOrderByCreatedAtDesc();
}
