package com.example.orderms.notify;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class SlackNotifier {
    private final boolean enabled;
    private final String webhookUrl;
    private final WebClient client = WebClient.create();

    public SlackNotifier(
            @Value("${app.notify.slack.enabled:false}") boolean enabled,
            @Value("${app.notify.slack.webhookUrl:}") String webhookUrl) {
        this.enabled = enabled;
        this.webhookUrl = webhookUrl;
    }

    public void notifyDLQ(String text) {
        if (!enabled || webhookUrl == null || webhookUrl.isBlank()) return;
        String payload = "{\"text\":\"" + text.replace("\"", "\\\"") + "\"}";
        client.post()
                .uri(webhookUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
