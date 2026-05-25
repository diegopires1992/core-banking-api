package com.diegopires.core_banking_api.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Serviço para registrar eventos de auditoria.
 * Cada operação importante do sistema deve chamar audit.log().
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditService(AuditLogRepository auditLogRepository, ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Registra um evento de auditoria.
     * @param action   - O que aconteceu (ACCOUNT_CREATED, PIX_TRANSFER, etc.)
     * @param entity   - Qual entidade foi afetada (Account, Transaction, PixKey)
     * @param entityId - ID da entidade
     * @param performedBy - Quem fez (userId ou "system")
     * @param details  - Objeto com detalhes (será convertido para JSON)
     */
    public void log(String action, String entity, String entityId, String performedBy, Object details) {
        String detailsJson = null;
        if (details != null) {
            try {
                detailsJson = objectMapper.writeValueAsString(details);
            } catch (Exception e) {
                detailsJson = details.toString();
            }
        }

        AuditLog auditLog = new AuditLog(action, entity, entityId, performedBy, detailsJson);
        auditLogRepository.save(auditLog);
    }

    /**
     * Busca histórico de auditoria de uma entidade específica.
     */
    public List<AuditLog> findByEntity(String entity, String entityId) {
        return auditLogRepository.findByEntityAndEntityIdOrderByCreatedAtDesc(entity, entityId);
    }

    /**
     * Busca logs por tipo de ação.
     */
    public List<AuditLog> findByAction(String action) {
        return auditLogRepository.findByActionOrderByCreatedAtDesc(action);
    }

    /**
     * Todos os logs (cuidado: pode ser grande em produção, usar paginação).
     */
    public List<AuditLog> findAll() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc();
    }
}
