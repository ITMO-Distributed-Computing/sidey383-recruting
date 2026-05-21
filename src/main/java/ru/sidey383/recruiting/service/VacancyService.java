package ru.sidey383.recruiting.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sidey383.recruiting.dto.VacancyDto;
import ru.sidey383.recruiting.entity.Employer;
import ru.sidey383.recruiting.entity.Vacancy;
import ru.sidey383.recruiting.enums.VacancyStatus;
import ru.sidey383.recruiting.exception.ResourceNotFoundException;
import ru.sidey383.recruiting.repository.EmployerRepository;
import ru.sidey383.recruiting.repository.VacancyRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VacancyService {

    private final VacancyRepository vacancyRepository;
    private final EmployerRepository employerRepository;

    public List<VacancyDto> getAll() {
        return vacancyRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public VacancyDto getById(Long id) {
        Vacancy vacancy = vacancyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Вакансия с id=" + id + " не найдена"));
        return toDto(vacancy);
    }

    public VacancyDto create(VacancyDto dto, Long employerId) {
        Employer employer = employerRepository.findById(employerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Работодатель с id=" + employerId + " не найден"));

        Vacancy vacancy = new Vacancy();
        vacancy.setTitle(dto.getTitle());
        vacancy.setDescription(dto.getDescription());
        vacancy.setRequirements(dto.getRequirements());
        vacancy.setSalaryFrom(dto.getSalaryFrom());
        vacancy.setSalaryTo(dto.getSalaryTo());
        vacancy.setStatus(VacancyStatus.OPEN);
        vacancy.setCreatedAt(LocalDateTime.now());
        vacancy.setEmployer(employer);

        return toDto(vacancyRepository.save(vacancy));
    }

    public VacancyDto close(Long id, Long employerId) {
        Vacancy vacancy = vacancyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Вакансия с id=" + id + " не найдена"));
        vacancy.setStatus(VacancyStatus.CLOSED);
        return toDto(vacancyRepository.save(vacancy));
    }

    private VacancyDto toDto(Vacancy vacancy) {
        return VacancyDto.builder()
                .id(vacancy.getId())
                .title(vacancy.getTitle())
                .description(vacancy.getDescription())
                .requirements(vacancy.getRequirements())
                .salaryFrom(vacancy.getSalaryFrom())
                .salaryTo(vacancy.getSalaryTo())
                .status(vacancy.getStatus())
                .createdAt(vacancy.getCreatedAt())
                .employerId(vacancy.getEmployer().getId())
                .build();
    }
}
