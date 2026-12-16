package ru.sidey383.posting.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.transaction.annotation.*;
import org.springframework.web.context.request.*;
import ru.sidey383.posting.dto.VacancyDto;
import ru.sidey383.posting.enums.VacancyStatus;
import ru.sidey383.posting.event.VacancyClosedEvent;
import ru.sidey383.posting.repository.*;
import java.util.concurrent.CompletableFuture;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DataJpaTest(properties={"spring.flyway.enabled=false","spring.jpa.hibernate.ddl-auto=create-drop","outbox.poll-ms=3600000"})
@Import({VacancyService.class,OutboxPublisher.class,OutboxIntegrationTest.JsonConfig.class})
@Transactional(propagation=Propagation.NOT_SUPPORTED)
class OutboxIntegrationTest {
    @org.springframework.boot.test.context.TestConfiguration static class JsonConfig { @Bean ObjectMapper json(){return new ObjectMapper();} }
    @Autowired VacancyService vacancies;
    @Autowired VacancyRepository repository;
    @Autowired OutboxRepository outbox;
    @Autowired OutboxPublisher publisher;
    @MockBean KafkaTemplate<String,VacancyClosedEvent> kafka;
    @BeforeEach void identity(){
        outbox.deleteAll();repository.deleteAll();
        var request=new MockHttpServletRequest();request.addHeader("X-User-Id","7");request.addHeader("X-User-Role","EMPLOYER");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }
    @AfterEach void clear(){RequestContextHolder.resetRequestAttributes();}
    @Test void closureSurvivesUnavailableKafkaAndIsNotDuplicatedByRepeatPatch() throws Exception {
        var vacancy=vacancies.create(VacancyDto.builder().title("Test").employerId(999L).build());
        assertThat(vacancy.getEmployerId()).isEqualTo(7L);
        var close=VacancyDto.builder().status(VacancyStatus.CLOSED).build();
        vacancies.patch(vacancy.getId(),close);
        vacancies.patch(vacancy.getId(),close);
        assertThat(outbox.count()).isEqualTo(1);
        when(kafka.send(anyString(),anyString(),any(VacancyClosedEvent.class)))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker unavailable")));
        assertThatThrownBy(()->publisher.publishPending()).hasCauseInstanceOf(IllegalStateException.class);
        assertThat(outbox.findAll().getFirst().getPublishedAt()).isNull();
        assertThat(repository.findById(vacancy.getId()).orElseThrow().getStatus()).isEqualTo(VacancyStatus.CLOSED);
        when(kafka.send(anyString(),anyString(),any(VacancyClosedEvent.class))).thenReturn(CompletableFuture.completedFuture(null));
        publisher.publishPending();
        assertThat(outbox.findAll().getFirst().getPublishedAt()).isNotNull();
    }
    @Test void otherEmployerCannotCloseVacancy(){
        var vacancy=vacancies.create(VacancyDto.builder().title("Test").build());
        var request=new MockHttpServletRequest();request.addHeader("X-User-Id","8");request.addHeader("X-User-Role","EMPLOYER");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        assertThatThrownBy(()->vacancies.patch(vacancy.getId(),VacancyDto.builder().status(VacancyStatus.CLOSED).build()))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
        assertThat(outbox.count()).isZero();
    }
}
