package ru.sidey383.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sidey383.application.dto.ApplicationDto;
import ru.sidey383.application.entity.Application;
import ru.sidey383.application.enums.ApplicationStatus;
import ru.sidey383.application.exception.ConflictException;
import ru.sidey383.application.exception.ResourceNotFoundException;
import ru.sidey383.application.repository.ApplicationRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationDto apply(Long vacancyId, Long resumeId, Long jobSeekerId) {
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
        return applicationRepository.findByVacancyId(vacancyId).stream().map(this::toDto).toList();
    }

    public ApplicationDto getById(Long id) {
        return toDto(applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application with id=" + id + " not found")));
    }

    public void delete(Long id) {
        if (!applicationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Application with id=" + id + " not found");
        }
        applicationRepository.deleteById(id);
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
