package com.codingshuttle.paystack.operations.webhook;

import com.codingshuttle.paystack.common.enums.WebhookEventStatus;
import com.codingshuttle.paystack.operations.entity.WebhookEvent;
import com.codingshuttle.paystack.operations.repository.WebhookEventRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.swing.text.html.Option;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookDeliverExecutor {

    private final WebhookEventRepository webhookEventRepository;
    private final WebhookRetryQueue webhookRetryQueue;
    private final RestClient restClient;
    private final WebhookDlqRecorder  webhookDlqRecorder;

    private static final List<Duration> BACKOFF = List.of(
            Duration.ofMinutes(1), Duration.ofMinutes(5), Duration.ofMinutes(30),
            Duration.ofHours(2), Duration.ofHours(8), Duration.ofHours(24)
    );

    private final int MAX_ATTEMPTS = 7;

    @Value("${webhook.delivery-signature-header:X-Paystack-Signature}")
    private String signatureHeader;

    @Transactional()
    public void deliver(UUID webhookEventId) {
        Optional<WebhookEvent> webhookEvent = webhookEventRepository.findById(webhookEventId);

        if (webhookEvent.isEmpty()) {
         log.warn("No Webhook event with id {}", webhookEventId);
         return;
        }
        WebhookEvent event = webhookEvent.get();

        if (event.getStatus() == WebhookEventStatus.DELIVERED || event.getStatus() == WebhookEventStatus.DEAD) {
            log.warn("Cannot deliver the event {} in status: {}", webhookEventId, event.getStatus());
            return;
        }

        event.setAttempts(event.getAttempts() + 1);
        event.setLastAttemptAt(LocalDateTime.now());

        try {
            var response = restClient.post()
                    .uri(event.getTargetUrl())
                    .header(signatureHeader, event.getSignature())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "event", event.getEventType(),
                            "payload", event.getPayload()
                    )).retrieve()
                    .toBodilessEntity();
            int statusCode = response.getStatusCode().value();
            event.setLastResponseCode(statusCode);

            if (response.getStatusCode().is2xxSuccessful()) {
                event.setStatus(WebhookEventStatus.DELIVERED);
                event.setDeliveredAt(LocalDateTime.now());
                webhookEventRepository.save(event);
                log.info("Successfully delivered the event {} in status: {}", webhookEventId, statusCode);
                return;
            }
            handleAttemptFailed(event, "HTTP"+statusCode);

        } catch (Exception e) {
            event.setLastResponseBody(e.getMessage());
            handleAttemptFailed(event, e.getMessage());
            log.error("Got RestClient exception", e);
        }

    }

    private void handleAttemptFailed(WebhookEvent event, String error) {
        event.setLastResponseBody(error);

        if (event.getAttempts() >= MAX_ATTEMPTS) {
            event.setStatus(WebhookEventStatus.DEAD);

            // Dlq recordings
            webhookDlqRecorder.recordAfterAttemptsExhausted(event, error);
            return;
        }

        Duration backoff = BACKOFF.get(event.getAttempts()-1);
        LocalDateTime nextRetryAt = LocalDateTime.now().plus(backoff);
        event.setStatus(WebhookEventStatus.FAILED);
        event.setNextRetryAt(nextRetryAt);
        webhookEventRepository.save(event);

        webhookRetryQueue.enqueue(event.getId(), nextRetryAt);

        log.error("Handling {} attempt failed for webhook event {}. Next Retry at {} ", event.getAttempts(), event.getId(), nextRetryAt);
    }


}





















