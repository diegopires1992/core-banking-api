package com.diegopires.core_banking_api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import java.util.Optional;

/**
 * Verifica se uma Idempotency-Key já foi processada.
 * Se sim, retorna a resposta salva. Se não, salva após processar.
 */
@Service
public class IdempotencyService {

    private final IdempotencyRepository idempotencyRepository;
    private final ObjectMapper objectMapper;

    public IdempotencyService(IdempotencyRepository idempotencyRepository, ObjectMapper objectMapper) {
        this.idempotencyRepository = idempotencyRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Verifica se a key já existe (já foi processada antes).
     */
    public Optional<IdempotencyRecord> findByKey(String key) {
        return idempotencyRepository.findByIdempotencyKey(key);
    }

    /**
     * Salva a key + resposta após processar com sucesso.
     */
    public void saveResponse(String key, Object responseBody, int status) {
        try {
            String json = objectMapper.writeValueAsString(responseBody);
            IdempotencyRecord record = new IdempotencyRecord(key, json, status);
            idempotencyRepository.save(record);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save idempotency record", e);
        }
    }
}
