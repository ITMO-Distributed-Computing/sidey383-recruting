package ru.sidey383.application.service;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.*;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.*;
import ru.sidey383.application.consumer.VacancyEventConsumer;
import ru.sidey383.application.entity.Application;
import ru.sidey383.application.event.VacancyClosedEvent;
import ru.sidey383.application.infrastructure.PostingClient;
import ru.sidey383.application.repository.*;
import ru.sidey383.application.enums.ApplicationStatus;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest(properties={"spring.flyway.enabled=false","spring.jpa.hibernate.ddl-auto=create-drop"})
@Import({VacancyEventConsumer.class,ApplicationService.class})
@Transactional(propagation=Propagation.NOT_SUPPORTED)
class EventIntegrationTest {
    @Autowired VacancyEventConsumer consumer;
    @Autowired ApplicationService service;
    @Autowired ApplicationRepository applications;
    @Autowired ProcessedEventRepository processed;
    @Autowired ClosedVacancyRepository closed;
    @MockBean PostingClient postings;
    @BeforeEach void setup(){
        applications.deleteAll();processed.deleteAll();closed.deleteAll();
        var request=new MockHttpServletRequest();request.addHeader("X-User-Id","3");request.addHeader("X-User-Role","JOB_SEEKER");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        when(postings.vacancy(5L)).thenReturn(new PostingClient.VacancyInfo(5L,7L,"OPEN"));
        when(postings.resume(2L)).thenReturn(new PostingClient.ResumeInfo(2L,3L,"https://storage/resume"));
    }
    @AfterEach void clear(){RequestContextHolder.resetRequestAttributes();}
    @Test void redeliveryIsIdempotentAndLateApplicationIsRejected(){
        var application=service.apply(5L,2L,3L);
        var event=new VacancyClosedEvent(UUID.randomUUID(),5L,1);
        consumer.onVacancyClosed(event);consumer.onVacancyClosed(event);
        assertThat(processed.count()).isEqualTo(1);
        assertThat(applications.findById(application.getId()).orElseThrow().getStatus()).isEqualTo(ApplicationStatus.CANCELLED);
        assertThatThrownBy(()->service.apply(5L,2L,3L)).isInstanceOf(ru.sidey383.application.exception.ConflictException.class);
    }
    @Test void resumeMustBelongToActor(){
        when(postings.resume(2L)).thenReturn(new PostingClient.ResumeInfo(2L,99L,"https://storage/resume"));
        assertThatThrownBy(()->service.apply(5L,2L,3L)).isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
        assertThat(applications.count()).isZero();
    }
    @Test void unknownSchemaIsNotAcknowledgedAsProcessed(){
        assertThatThrownBy(()->consumer.onVacancyClosed(new VacancyClosedEvent(UUID.randomUUID(),5L,2)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(processed.count()).isZero();assertThat(closed.count()).isZero();
    }
}
