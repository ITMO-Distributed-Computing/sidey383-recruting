package ru.sidey383.recruiting.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sidey383.recruiting.dto.OfferDto;
import ru.sidey383.recruiting.dto.OfferResponseDto;
import ru.sidey383.recruiting.entity.*;
import ru.sidey383.recruiting.enums.ApplicationStatus;
import ru.sidey383.recruiting.enums.OfferType;
import ru.sidey383.recruiting.enums.ResponseType;
import ru.sidey383.recruiting.enums.VacancyStatus;
import ru.sidey383.recruiting.exception.ConflictException;
import ru.sidey383.recruiting.repository.ApplicationRepository;
import ru.sidey383.recruiting.repository.OfferRepository;
import ru.sidey383.recruiting.repository.OfferResponseRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferServiceTest {

    @Mock
    private OfferRepository offerRepository;

    @Mock
    private OfferResponseRepository offerResponseRepository;

    @Mock
    private ApplicationRepository applicationRepository;

    @InjectMocks
    private OfferService offerService;

    private Employer buildEmployer(Long id) {
        Employer employer = new Employer();
        employer.setId(id);
        employer.setEmail("employer@test.com");
        employer.setPassword("pass");
        employer.setRegisteredAt(LocalDateTime.now());
        return employer;
    }

    private JobSeeker buildJobSeeker(Long id) {
        JobSeeker jobSeeker = new JobSeeker();
        jobSeeker.setId(id);
        jobSeeker.setEmail("seeker@test.com");
        jobSeeker.setPassword("pass");
        jobSeeker.setRegisteredAt(LocalDateTime.now());
        return jobSeeker;
    }

    private Vacancy buildVacancy(Long id) {
        Vacancy vacancy = new Vacancy();
        vacancy.setId(id);
        vacancy.setTitle("Java Developer");
        vacancy.setStatus(VacancyStatus.OPEN);
        vacancy.setCreatedAt(LocalDateTime.now());
        vacancy.setEmployer(buildEmployer(1L));
        return vacancy;
    }

    private Resume buildResume(Long id, JobSeeker jobSeeker) {
        Resume resume = new Resume();
        resume.setId(id);
        resume.setTitle("Resume");
        resume.setFileId("file-uuid");
        resume.setOriginalFileName("resume.pdf");
        resume.setCreatedAt(LocalDateTime.now());
        resume.setJobSeeker(jobSeeker);
        return resume;
    }

    private Application buildApplication(Long id) {
        JobSeeker jobSeeker = buildJobSeeker(1L);
        Resume resume = buildResume(1L, jobSeeker);
        Application application = new Application();
        application.setId(id);
        application.setVacancy(buildVacancy(1L));
        application.setResume(resume);
        application.setJobSeeker(jobSeeker);
        application.setStatus(ApplicationStatus.PENDING);
        application.setCreatedAt(LocalDateTime.now());
        return application;
    }

    private Offer buildOffer(Long id, Application application) {
        Offer offer = new Offer();
        offer.setId(id);
        offer.setMessage("Приглашаем вас на интервью");
        offer.setType(OfferType.INVITE);
        offer.setIsRead(false);
        offer.setCreatedAt(LocalDateTime.now());
        offer.setApplication(application);
        return offer;
    }

    @Test
    void sendOffer_validInput_createsOffer() {
        Application application = buildApplication(1L);
        Offer savedOffer = buildOffer(1L, application);

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(offerRepository.findByApplicationId(1L)).thenReturn(Optional.empty());
        when(offerRepository.save(any(Offer.class))).thenReturn(savedOffer);
        when(applicationRepository.save(any(Application.class))).thenReturn(application);

        OfferDto dto = OfferDto.builder()
                .message("Приглашаем вас на интервью")
                .type(OfferType.INVITE)
                .build();

        OfferDto result = offerService.sendOffer(1L, dto, 1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getType()).isEqualTo(OfferType.INVITE);
        verify(offerRepository).save(any(Offer.class));
        verify(applicationRepository).save(any(Application.class));
    }

    @Test
    void sendOffer_offerAlreadyExists_throwsConflictException() {
        Application application = buildApplication(1L);
        Offer existingOffer = buildOffer(1L, application);

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(offerRepository.findByApplicationId(1L)).thenReturn(Optional.of(existingOffer));

        OfferDto dto = OfferDto.builder()
                .message("Другое сообщение")
                .type(OfferType.INVITE)
                .build();

        assertThatThrownBy(() -> offerService.sendOffer(1L, dto, 1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("уже имеет ответ");
    }

    @Test
    void getOffersForJobSeeker_returnsInvites() {
        Application application = buildApplication(1L);
        Offer offer = buildOffer(1L, application);

        when(offerRepository.findInvitesByJobSeekerId(1L)).thenReturn(List.of(offer));

        List<OfferDto> result = offerService.getOffersForJobSeeker(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo(OfferType.INVITE);
    }

    @Test
    void respond_validInput_savesResponse() {
        Application application = buildApplication(1L);
        Offer offer = buildOffer(1L, application);

        OfferResponse savedResponse = new OfferResponse();
        savedResponse.setId(1L);
        savedResponse.setMessage("Принимаю предложение");
        savedResponse.setType(ResponseType.ACCEPT);
        savedResponse.setCreatedAt(LocalDateTime.now());
        savedResponse.setOffer(offer);

        when(offerRepository.findById(1L)).thenReturn(Optional.of(offer));
        when(offerRepository.save(any(Offer.class))).thenReturn(offer);
        when(offerResponseRepository.save(any(OfferResponse.class))).thenReturn(savedResponse);

        OfferResponseDto dto = OfferResponseDto.builder()
                .message("Принимаю предложение")
                .type(ResponseType.ACCEPT)
                .build();

        OfferResponseDto result = offerService.respond(1L, dto, 1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getType()).isEqualTo(ResponseType.ACCEPT);
        verify(offerRepository).save(any(Offer.class));
        verify(offerResponseRepository).save(any(OfferResponse.class));
    }
}
