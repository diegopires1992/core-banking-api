package com.diegopires.core_banking_api.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

/**
 * Serviço para salvar eventos na Outbox.
 * Deve ser chamado DENTRO da mesma @Transactional da operação de negócio.
 * Assim, se o banco falhar, nem o dado nem o evento são salvos.
 */
@Service
public class OutboxService {

    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OutboxService(OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Salva um evento na outbox (será publicado no Kafka pelo OutboxPublisher).
     *
     * @param topic       - Topic Kafka destino (ex: "pix-transfer")
     * @param eventType   - Tipo do evento (ex: "PIX_COMPLETED")
     * @param aggregateId - ID para particionamento (ex: accountNumber)
     * @param payload     - Objeto que será serializado como JSON
     */
    public void saveEvent(String topic, String eventType, String aggregateId, Object payload) {
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize outbox event", e);
        }

        OutboxEvent event = new OutboxEvent(topic, eventType, aggregateId, json);
        outboxRepository.save(event);
    }
}
