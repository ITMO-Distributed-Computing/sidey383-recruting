package ru.sidey383.posting.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.sidey383.posting.dto.VacancyDto;
import ru.sidey383.posting.entity.Vacancy;
import ru.sidey383.posting.enums.VacancyStatus;
import ru.sidey383.posting.event.VacancyClosedEvent;
import ru.sidey383.posting.exception.ResourceNotFoundException;
import ru.sidey383.posting.repository.VacancyRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VacancyService {

    static final String VACANCY_EVENTS_TOPIC = "vacancy-events";

    private final VacancyRepository vacancyRepository;
    private final KafkaTemplate<String, VacancyClosedEvent> kafkaTemplate;

    public List<VacancyDto> getAll() {
        return vacancyRepository.findAll().stream().map(this::toDto).toList();
    }

    public VacancyDto getById(Long id) {
        return toDto(vacancyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vacancy with id=" + id + " not found")));
    }

    public VacancyDto create(VacancyDto dto) {
        Vacancy vacancy = new Vacancy();
        vacancy.setTitle(dto.getTitle());
        vacancy.setDescription(dto.getDescription());
        vacancy.setRequirements(dto.getRequirements());
        vacancy.setSalaryFrom(dto.getSalaryFrom());
        vacancy.setSalaryTo(dto.getSalaryTo());
        vacancy.setStatus(VacancyStatus.OPEN);
        vacancy.setCreatedAt(LocalDateTime.now());
        vacancy.setEmployerId(dto.getEmployerId());
        return toDto(vacancyRepository.save(vacancy));
    }

    public VacancyDto patch(Long id, VacancyDto dto) {
        Vacancy vacancy = vacancyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vacancy with id=" + id + " not found"));
        if (dto.getTitle() != null) vacancy.setTitle(dto.getTitle());
        if (dto.getDescription() != null) vacancy.setDescription(dto.getDescription());
        if (dto.getRequirements() != null) vacancy.setRequirements(dto.getRequirements());
        if (dto.getSalaryFrom() != null) vacancy.setSalaryFrom(dto.getSalaryFrom());
        if (dto.getSalaryTo() != null) vacancy.setSalaryTo(dto.getSalaryTo());
        boolean closing = dto.getStatus() == VacancyStatus.CLOSED
                && vacancy.getStatus() != VacancyStatus.CLOSED;
        if (dto.getStatus() != null) vacancy.setStatus(dto.getStatus());
        VacancyDto saved = toDto(vacancyRepository.save(vacancy));
        if (closing) {
            kafkaTemplate.send(VACANCY_EVENTS_TOPIC, String.valueOf(id), new VacancyClosedEvent(id));
        }
        return saved;
    }

    public void delete(Long id) {
        if (!vacancyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vacancy with id=" + id + " not found");
        }
        vacancyRepository.deleteById(id);
    }

    private VacancyDto toDto(Vacancy v) {
        return VacancyDto.builder()
                .id(v.getId()).title(v.getTitle()).description(v.getDescription())
                .requirements(v.getRequirements()).salaryFrom(v.getSalaryFrom())
                .salaryTo(v.getSalaryTo()).status(v.getStatus())
                .createdAt(v.getCreatedAt()).employerId(v.getEmployerId()).build();
    }
}
