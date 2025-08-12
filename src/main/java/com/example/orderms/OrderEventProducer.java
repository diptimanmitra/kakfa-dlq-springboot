package com.example.orderms.producer;

import com.example.orderms.model.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper mapper = new ObjectMapper();
    private final String topic;

    public OrderEventProducer(KafkaTemplate<String, String> kafkaTemplate,
                              @Value("${app.topics.main}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void send(OrderEvent event) {
        try {
            String key = event.getOrderId();
            String value = mapper.writeValueAsString(event);
            kafkaTemplate.send(topic, key, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
