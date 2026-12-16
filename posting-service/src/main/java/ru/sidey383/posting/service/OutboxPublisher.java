package ru.sidey383.posting.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.sidey383.posting.event.VacancyClosedEvent;
import ru.sidey383.posting.repository.OutboxRepository;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Component @RequiredArgsConstructor
public class OutboxPublisher {
    private final OutboxRepository outbox;
    private final KafkaTemplate<String, VacancyClosedEvent> kafka;
    private final ObjectMapper json;

    @Scheduled(fixedDelayString="${outbox.poll-ms:1000}", initialDelayString="${outbox.poll-ms:1000}")
    @Transactional
    public void publishPending() throws Exception {
        // The DB row lock coordinates publishers in different replicas.
        // Kafka ack precedes commit; a crash between them causes a safe duplicate.
        for (var row : outbox.pending(PageRequest.of(0, 10))) {
            var event = json.readValue(row.getPayload(), VacancyClosedEvent.class);
            kafka.send("vacancy-events", row.getAggregateId().toString(), event).get(12, TimeUnit.SECONDS);
            row.setPublishedAt(Instant.now());
        }
    }
}
