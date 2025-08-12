package com.example.orderms.consumer;

import com.example.orderms.metrics.DLQMetrics;
import com.example.orderms.model.DLQEnvelope;
import com.example.orderms.model.OrderEvent;
import com.example.orderms.notify.NotificationService;
import com.example.orderms.notify.SlackNotifier;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class OrderEventConsumer {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper mapper = new ObjectMapper();
    private final String dlqTopic;
    private final DLQMetrics dlqMetrics;
    private final NotificationService notificationService;
    private final SlackNotifier slackNotifier;

    public OrderEventConsumer(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.topics.dlq}") String dlqTopic,
            DLQMetrics dlqMetrics,
            NotificationService notificationService,
            SlackNotifier slackNotifier) {
        this.kafkaTemplate = kafkaTemplate;
        this.dlqTopic = dlqTopic;
        this.dlqMetrics = dlqMetrics;
        this.notificationService = notificationService;
        this.slackNotifier = slackNotifier;
    }

    @KafkaListener(topics = "${app.topics.main}", containerFactory = "kafkaListenerContainerFactory")
    public void onMessage(ConsumerRecord<String, String> record) {
        try {
            OrderEvent ev = mapper.readValue(record.value(), OrderEvent.class);

            if ("RESULTED".equalsIgnoreCase(ev.getStatus()) && (ev.getData() == null || ev.getData().isBlank())) {
                publishToDLQ(record, ev, "Null data for RESULTED status");
                return;
            }

            process(ev);

        } catch (Exception ex) {
            publishToDLQ(record, null, "Exception: " + ex.getMessage());
        }
    }

    private void process(OrderEvent ev) {
        System.out.println("Processed order: " + ev.getOrderId());
    }

    private void publishToDLQ(ConsumerRecord<String, String> record, OrderEvent ev, String error) {
        try {
            Map<String, String> headerMap = new HashMap<>();
            for (Header h : record.headers()) {
                headerMap.put(h.key(), h.value() == null ? "" : new String(h.value(), StandardCharsets.UTF_8));
            }

            DLQEnvelope envelope = new DLQEnvelope();
            envelope.setOriginalKey(record.key());
            envelope.setOriginalTopic(record.topic());
            envelope.setOriginalPartition(record.partition());
            envelope.setOriginalOffset(record.offset());
            envelope.setTimestamp(System.currentTimeMillis());
            envelope.setPayload(ev);
            envelope.setError(error);
            envelope.setHeaders(headerMap);

            String dlqValue = mapper.writeValueAsString(envelope);
            kafkaTemplate.send(dlqTopic, record.key(), dlqValue);
            dlqMetrics.increment();

            String subject = "DLQ event: key=" + record.key();
            String body = "Error: " + error +
                    "\nTopic: " + record.topic() +
                    "\nPartition: " + record.partition() +
                    "\nOffset: " + record.offset() +
                    "\nValue: " + record.value();
            notificationService.notifyDLQ(subject, body);
            slackNotifier.notifyDLQ(subject + "\n" + body);

            System.err.println("Sent to DLQ: key=" + record.key() + " error=" + error);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
