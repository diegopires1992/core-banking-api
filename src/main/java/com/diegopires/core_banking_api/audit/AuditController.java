package com.diegopires.core_banking_api.audit;

import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    // Todos os logs de auditoria
    @GetMapping
    public List<AuditLog> findAll() {
        return auditService.findAll();
    }

    // Logs de uma entidade específica (ex: /api/audit/Account/1)
    @Operation(summary = "Get audit logs for a specific entity")
    @ApiResponse(responseCode = "200", description = "List of audit logs for the entity")
    @GetMapping("/{entity}/{entityId}")
    public List<AuditLog> findByEntity(@PathVariable String entity, @PathVariable String entityId) {
        return auditService.findByEntity(entity, entityId);
    }

    // Logs por ação (ex: /api/audit/action/PIX_TRANSFER)
    @Operation(summary = "Get audit logs by action")
    @ApiResponse(responseCode = "200", description = "List of audit logs for the action")
    @GetMapping("/action/{action}")
    public List<AuditLog> findByAction(@PathVariable String action) {
        return auditService.findByAction(action);
    }
}
