package com.user_service.kafkaproducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onebank.common.events.NotificationEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationProducer {

    @Autowired
    KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    ObjectMapper objectMapper;

    public void send(NotificationEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("user-notification", payload);
        } catch (Exception e) {
            throw new RuntimeException("Kafka serialization failed", e);
        }
    }
}
