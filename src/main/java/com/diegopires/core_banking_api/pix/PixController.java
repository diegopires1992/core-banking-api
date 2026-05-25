package com.diegopires.core_banking_api.pix;

import com.diegopires.core_banking_api.config.IdempotencyRecord;
import com.diegopires.core_banking_api.config.IdempotencyService;
import com.diegopires.core_banking_api.transaction.Transaction;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/pix")
public class PixController {

    private final PixTransferService pixTransferService;
    private final IdempotencyService idempotencyService;
    private final DuplicateTransferDetector duplicateDetector;

    public PixController(PixTransferService pixTransferService,
                         IdempotencyService idempotencyService,
                         DuplicateTransferDetector duplicateDetector) {
        this.pixTransferService = pixTransferService;
        this.idempotencyService = idempotencyService;
        this.duplicateDetector = duplicateDetector;
    }

    @PostMapping("/keys/{accountId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PixKey registerKey(@PathVariable Long accountId, @RequestBody CreatePixKeyRequest request) {
        return pixTransferService.registerKey(accountId, request.getKeyType(), request.getKeyValue());
    }

    @GetMapping("/keys/{accountId}")
    public List<PixKey> getKeys(@PathVariable Long accountId) {
        return pixTransferService.getKeysByAccount(accountId);
    }

    /**
     * Transferência PIX com duas proteções:
     * 1. Idempotency-Key (header) → evita duplicata técnica (rede caiu)
     * 2. Anti-duplicidade → mesmo valor + destino em 1h (proteção de negócio)
     */
    @PostMapping("/transfer")
    public ResponseEntity<Object> transfer(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody PixTransferRequest request) {

        // PROTEÇÃO 1: Idempotency-Key (se enviada)
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<IdempotencyRecord> existing = idempotencyService.findByKey(idempotencyKey);
            if (existing.isPresent()) {
                // Já processou essa key antes → retorna resposta salva com header indicando duplicata
                return ResponseEntity
                        .status(existing.get().getResponseStatus())
                        .header("X-Idempotency-Replayed", "true")
                        .header("X-Original-Created-At", existing.get().getCreatedAt().toString())
                        .body("This request was already processed. Returning cached response: "
                                + existing.get().getResponseBody());
            }
        }

        // PROTEÇÃO 2: Anti-duplicidade (mesmo valor + destino em 1h)
        if (!request.isForceTransfer()) {
            // Resolve a conta destino pela chave PIX para comparar
            String toAccount = pixTransferService.resolveAccountByPixKey(request.getToPixKey());

            if (duplicateDetector.isDuplicate(request.getFromAccountNumber(), toAccount, request.getAmount())) {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body("Duplicate transfer detected. Same amount to same destination within 1 hour. "
                                + "Set forceTransfer: true to proceed.");
            }
        }

        // Processa a transferência
        Transaction transaction = pixTransferService.transfer(request);

        // Salva no registro de idempotency (se key foi enviada)
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            idempotencyService.saveResponse(idempotencyKey, transaction, 200);
        }

        return ResponseEntity.ok(transaction);
    }
}
