package ru.sidey383.recruiting.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sidey383.recruiting.dto.ApplicationDto;
import ru.sidey383.recruiting.entity.Application;
import ru.sidey383.recruiting.entity.JobSeeker;
import ru.sidey383.recruiting.entity.Resume;
import ru.sidey383.recruiting.entity.Vacancy;
import ru.sidey383.recruiting.enums.ApplicationStatus;
import ru.sidey383.recruiting.enums.VacancyStatus;
import ru.sidey383.recruiting.exception.ConflictException;
import ru.sidey383.recruiting.exception.ResourceNotFoundException;
import ru.sidey383.recruiting.repository.ApplicationRepository;
import ru.sidey383.recruiting.repository.JobSeekerRepository;
import ru.sidey383.recruiting.repository.ResumeRepository;
import ru.sidey383.recruiting.repository.VacancyRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final VacancyRepository vacancyRepository;
    private final ResumeRepository resumeRepository;
    private final JobSeekerRepository jobSeekerRepository;

    public ApplicationDto apply(Long vacancyId, Long resumeId, Long jobSeekerId) {
        Vacancy vacancy = vacancyRepository.findById(vacancyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Вакансия с id=" + vacancyId + " не найдена"));

        if (vacancy.getStatus() != VacancyStatus.OPEN) {
            throw new ConflictException("Вакансия закрыта и не принимает отклики");
        }

        List<Application> existing = applicationRepository.findByJobSeekerIdAndVacancyId(jobSeekerId, vacancyId);
        if (!existing.isEmpty()) {
            throw new ConflictException("Вы уже откликались на эту вакансию");
        }

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Резюме с id=" + resumeId + " не найдено"));

        JobSeeker jobSeeker = jobSeekerRepository.findById(jobSeekerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Соискатель с id=" + jobSeekerId + " не найден"));

        Application application = new Application();
        application.setVacancy(vacancy);
        application.setResume(resume);
        application.setJobSeeker(jobSeeker);
        application.setStatus(ApplicationStatus.PENDING);
        application.setCreatedAt(LocalDateTime.now());

        return toDto(applicationRepository.save(application));
    }

    public List<ApplicationDto> getByVacancy(Long vacancyId, Long employerId) {
        return applicationRepository.findByVacancyId(vacancyId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private ApplicationDto toDto(Application application) {
        return ApplicationDto.builder()
                .id(application.getId())
                .createdAt(application.getCreatedAt())
                .status(application.getStatus())
                .vacancyId(application.getVacancy().getId())
                .resumeId(application.getResume().getId())
                .jobSeekerId(application.getJobSeeker().getId())
                .build();
    }
}
