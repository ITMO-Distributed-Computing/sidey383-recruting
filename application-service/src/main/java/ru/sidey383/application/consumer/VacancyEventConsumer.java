package ru.sidey383.application.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.sidey383.application.entity.Application;
import ru.sidey383.application.enums.ApplicationStatus;
import ru.sidey383.application.event.VacancyClosedEvent;
import ru.sidey383.application.repository.ApplicationRepository;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class VacancyEventConsumer {

    private final ApplicationRepository applicationRepository;

    @KafkaListener(topics = "vacancy-events", groupId = "application-service")
    public void onVacancyClosed(VacancyClosedEvent event) {
        log.info("Vacancy closed: {}", event.getVacancyId());
        List<Application> pending = applicationRepository
                .findByVacancyId(event.getVacancyId()).stream()
                .filter(a -> a.getStatus() == ApplicationStatus.PENDING)
                .toList();
        pending.forEach(a -> a.setStatus(ApplicationStatus.CANCELLED));
        applicationRepository.saveAll(pending);
        log.info("Cancelled {} applications for vacancy {}", pending.size(), event.getVacancyId());
    }
}
