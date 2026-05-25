package com.diegopires.core_banking_api.outbox;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduler que roda a cada 5 segundos:
 * 1. Busca eventos PENDING na tabela outbox
 * 2. Publica cada um no Kafka
 * 3. Marca como SENT (ou FAILED se der erro)
 *
 * É ele que "conecta" o banco ao Kafka de forma segura.
 */
@Component
public class OutboxPublisher {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxPublisher(OutboxRepository outboxRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    // Executa a cada 5 segundos
    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {
        List<OutboxEvent> pendingEvents = outboxRepository.findByStatusOrderByCreatedAtAsc("PENDING");

        for (OutboxEvent event : pendingEvents) {
            try {
                // Publica no Kafka: topic, key (para particionamento), payload JSON
                kafkaTemplate.send(event.getTopic(), event.getAggregateId(), event.getPayload());

                // Sucesso → marca como SENT
                event.setStatus("SENT");
                event.setSentAt(LocalDateTime.now());

            } catch (Exception e) {
                // Falha → marca como FAILED (será retentado na próxima execução ou manualmente)
                event.setStatus("FAILED");
            }

            outboxRepository.save(event);
        }
    }
}
