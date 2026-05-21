package ru.sidey383.recruiting.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sidey383.recruiting.dto.ApplicationDto;
import ru.sidey383.recruiting.entity.*;
import ru.sidey383.recruiting.enums.ApplicationStatus;
import ru.sidey383.recruiting.enums.VacancyStatus;
import ru.sidey383.recruiting.exception.ConflictException;
import ru.sidey383.recruiting.repository.ApplicationRepository;
import ru.sidey383.recruiting.repository.JobSeekerRepository;
import ru.sidey383.recruiting.repository.ResumeRepository;
import ru.sidey383.recruiting.repository.VacancyRepository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private VacancyRepository vacancyRepository;

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private JobSeekerRepository jobSeekerRepository;

    @InjectMocks
    private ApplicationService applicationService;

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
        jobSeeker.setFirstName("Ivan");
        jobSeeker.setLastName("Ivanov");
        return jobSeeker;
    }

    private Vacancy buildVacancy(Long id, VacancyStatus status) {
        Employer employer = buildEmployer(1L);
        Vacancy vacancy = new Vacancy();
        vacancy.setId(id);
        vacancy.setTitle("Java Developer");
        vacancy.setStatus(status);
        vacancy.setCreatedAt(LocalDateTime.now());
        vacancy.setEmployer(employer);
        return vacancy;
    }

    private Resume buildResume(Long id, JobSeeker jobSeeker) {
        Resume resume = new Resume();
        resume.setId(id);
        resume.setTitle("My Resume");
        resume.setFileId("file-uuid");
        resume.setOriginalFileName("resume.pdf");
        resume.setCreatedAt(LocalDateTime.now());
        resume.setJobSeeker(jobSeeker);
        return resume;
    }

    private Application buildApplication(Long id, Vacancy vacancy, Resume resume, JobSeeker jobSeeker) {
        Application application = new Application();
        application.setId(id);
        application.setVacancy(vacancy);
        application.setResume(resume);
        application.setJobSeeker(jobSeeker);
        application.setStatus(ApplicationStatus.PENDING);
        application.setCreatedAt(LocalDateTime.now());
        return application;
    }

    @Test
    void apply_validInput_createsApplication() {
        Vacancy vacancy = buildVacancy(1L, VacancyStatus.OPEN);
        JobSeeker jobSeeker = buildJobSeeker(1L);
        Resume resume = buildResume(1L, jobSeeker);
        Application saved = buildApplication(1L, vacancy, resume, jobSeeker);

        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
        when(applicationRepository.findByJobSeekerIdAndVacancyId(1L, 1L)).thenReturn(Collections.emptyList());
        when(resumeRepository.findById(1L)).thenReturn(Optional.of(resume));
        when(jobSeekerRepository.findById(1L)).thenReturn(Optional.of(jobSeeker));
        when(applicationRepository.save(any(Application.class))).thenReturn(saved);

        ApplicationDto result = applicationService.apply(1L, 1L, 1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.PENDING);
        verify(applicationRepository).save(any(Application.class));
    }

    @Test
    void apply_closedVacancy_throwsConflictException() {
        Vacancy vacancy = buildVacancy(1L, VacancyStatus.CLOSED);
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));

        assertThatThrownBy(() -> applicationService.apply(1L, 1L, 1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("закрыта");
    }

    @Test
    void apply_alreadyApplied_throwsConflictException() {
        Vacancy vacancy = buildVacancy(1L, VacancyStatus.OPEN);
        JobSeeker jobSeeker = buildJobSeeker(1L);
        Resume resume = buildResume(1L, jobSeeker);
        Application existing = buildApplication(1L, vacancy, resume, jobSeeker);

        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
        when(applicationRepository.findByJobSeekerIdAndVacancyId(1L, 1L)).thenReturn(List.of(existing));

        assertThatThrownBy(() -> applicationService.apply(1L, 1L, 1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("уже откликались");
    }

    @Test
    void getByVacancy_returnsApplicationList() {
        Vacancy vacancy = buildVacancy(1L, VacancyStatus.OPEN);
        JobSeeker jobSeeker = buildJobSeeker(1L);
        Resume resume = buildResume(1L, jobSeeker);
        Application application = buildApplication(1L, vacancy, resume, jobSeeker);

        when(applicationRepository.findByVacancyId(1L)).thenReturn(List.of(application));

        List<ApplicationDto> result = applicationService.getByVacancy(1L, 1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getVacancyId()).isEqualTo(1L);
    }
}
