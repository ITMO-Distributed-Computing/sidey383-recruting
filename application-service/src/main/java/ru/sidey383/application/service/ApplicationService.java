package ru.sidey383.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sidey383.application.dto.ApplicationDto;
import ru.sidey383.application.entity.Application;
import ru.sidey383.application.enums.ApplicationStatus;
import ru.sidey383.application.exception.ConflictException;
import ru.sidey383.application.exception.ResourceNotFoundException;
import ru.sidey383.application.repository.ApplicationRepository;

import ru.sidey383.platform.Actor;
import ru.sidey383.application.infrastructure.PostingClient;
import ru.sidey383.application.repository.ClosedVacancyRepository;
import org.springframework.transaction.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

@Transactional(readOnly=true)
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final PostingClient postings;
    private final ClosedVacancyRepository closedVacancies;

    @Transactional(isolation=Isolation.SERIALIZABLE)
    public ApplicationDto apply(Long vacancyId, Long resumeId, Long jobSeekerId) {
        Actor.current().requireRole("JOB_SEEKER");
        Actor.current().requireOwner(jobSeekerId);
        if (vacancyId == null || resumeId == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "vacancyId and resumeId are required");
        if (closedVacancies.existsById(vacancyId) || !"OPEN".equals(postings.vacancy(vacancyId).status()))
            throw new ConflictException("Vacancy is closed");
        Actor.current().requireOwner(postings.resume(resumeId).jobSeekerId());
        if (!applicationRepository.findByJobSeekerIdAndVacancyId(jobSeekerId, vacancyId).isEmpty()) {
            throw new ConflictException("You have already applied for this vacancy");
        }

        Application application = new Application();
        application.setVacancyId(vacancyId);
        application.setResumeId(resumeId);
        application.setJobSeekerId(jobSeekerId);
        application.setStatus(ApplicationStatus.PENDING);
        application.setCreatedAt(LocalDateTime.now());

        return toDto(applicationRepository.save(application));
    }

    public List<ApplicationDto> getByVacancy(Long vacancyId) {
        Actor.current().requireRole("EMPLOYER");
        Actor.current().requireOwner(postings.vacancy(vacancyId).employerId());
        return applicationRepository.findByVacancyId(vacancyId).stream().map(this::toDto).toList();
    }

    public ApplicationDto getById(Long id) {
        var app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        authorize(app);
        return toDto(app);
    }

    public PostingClient.ResumeInfo getResume(Long id) {
        var app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        authorize(app);
        return postings.resume(app.getResumeId());
    }

    @Transactional
    public void delete(Long id) {
        var app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        Actor.current().requireRole("JOB_SEEKER");
        Actor.current().requireOwner(app.getJobSeekerId());
        applicationRepository.delete(app);
    }

    private void authorize(Application app) {
        var actor = Actor.current();
        if ("JOB_SEEKER".equals(actor.role())) actor.requireOwner(app.getJobSeekerId());
        else actor.requireOwner(postings.vacancy(app.getVacancyId()).employerId());
    }

    private ApplicationDto toDto(Application a) {
        return ApplicationDto.builder()
                .id(a.getId())
                .createdAt(a.getCreatedAt())
                .status(a.getStatus())
                .vacancyId(a.getVacancyId())
                .resumeId(a.getResumeId())
                .jobSeekerId(a.getJobSeekerId())
                .build();
    }
}
