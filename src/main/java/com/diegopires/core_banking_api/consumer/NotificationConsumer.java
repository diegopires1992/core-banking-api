package com.diegopires.core_banking_api.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumer que escuta transferências PIX e poderia:
 * - Enviar push notification para o usuário
 * - Enviar email/SMS de confirmação
 * - Notificar via WebSocket em tempo real
 *
 * Por enquanto, apenas loga no console (simulação).
 * Em produção, integraria com Firebase, Twilio, etc.
 */
@Component
public class NotificationConsumer {

    /**
     * Escuta o topic "pix-transfer" com group-id diferente.
     * Cada group-id recebe a mensagem independentemente.
     * Ou seja: AuditConsumer E NotificationConsumer recebem o MESMO evento.
     */
    @KafkaListener(topics = "pix-transfer", groupId = "notification-group")
    public void handlePixTransfer(String message) {
        System.out.println("[NotificationConsumer] Sending notification for PIX: " + message);

        // Aqui entraria a lógica real:
        // - Parse do JSON (message)
        // - Busca dados do usuário
        // - Envia push: "Você recebeu R$100 de Diego via PIX"
    }
}
