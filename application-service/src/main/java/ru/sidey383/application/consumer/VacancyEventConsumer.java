package ru.sidey383.application.consumer;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.*;
import ru.sidey383.application.entity.*;
import ru.sidey383.application.enums.ApplicationStatus;
import ru.sidey383.application.event.VacancyClosedEvent;
import ru.sidey383.application.repository.*;

@Component @RequiredArgsConstructor
public class VacancyEventConsumer {
    private final ApplicationRepository applications;
    private final ProcessedEventRepository processed;
    private final ClosedVacancyRepository closed;

    @KafkaListener(topics="vacancy-events", groupId="application-service")
    @Transactional(isolation=Isolation.SERIALIZABLE)
    public void onVacancyClosed(VacancyClosedEvent event) {
        if (event.eventId() == null || event.vacancyId() == null || event.schemaVersion() != 1)
            throw new IllegalArgumentException("Unsupported vacancy event");
        if (processed.existsById(event.eventId())) return;
        closed.save(new ClosedVacancy(event.vacancyId()));
        var pending = applications.findByVacancyId(event.vacancyId()).stream()
                .filter(a -> a.getStatus() == ApplicationStatus.PENDING).toList();
        pending.forEach(a -> a.setStatus(ApplicationStatus.CANCELLED));
        applications.saveAll(pending);
        processed.save(new ProcessedEvent(event.eventId()));
    }
}
