package com.diegopires.core_banking_api.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {

    // Busca eventos pendentes para publicar no Kafka
    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(String status);
}
