package ru.sidey383.posting.service;

import lombok.RequiredArgsConstructor;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.sidey383.posting.repository.OutboxRepository;
import ru.sidey383.posting.entity.OutboxEvent;
import ru.sidey383.platform.Actor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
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


    private final VacancyRepository vacancyRepository;
    private final OutboxRepository outbox;
    private final ObjectMapper json;

    public List<VacancyDto> getAll(int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page >= 0 and size 1..100 required");
        return vacancyRepository.findAll(org.springframework.data.domain.PageRequest.of(page, size, org.springframework.data.domain.Sort.by("id"))).stream().map(this::toDto).toList();
    }

    public VacancyDto getById(Long id) {
        return toDto(vacancyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vacancy with id=" + id + " not found")));
    }

    @Transactional
    public VacancyDto create(VacancyDto dto) {
        Actor.current().requireRole("EMPLOYER");
        dto.setEmployerId(Actor.current().id());
        if (dto.getTitle() == null || dto.getTitle().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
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

    @Transactional
    public VacancyDto patch(Long id, VacancyDto dto) {
        Vacancy vacancy = vacancyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vacancy with id=" + id + " not found"));
        Actor.current().requireRole("EMPLOYER");
        Actor.current().requireOwner(vacancy.getEmployerId());
        if (vacancy.getStatus() == VacancyStatus.CLOSED && dto.getStatus() == VacancyStatus.OPEN)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Closed vacancies cannot be reopened");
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
            appendClosedEvent(id);
        }
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Vacancy vacancy = vacancyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vacancy not found"));
        Actor.current().requireRole("EMPLOYER");
        Actor.current().requireOwner(vacancy.getEmployerId());
        if (vacancy.getStatus() != VacancyStatus.CLOSED) appendClosedEvent(id);
        vacancyRepository.delete(vacancy);
    }

    private void appendClosedEvent(Long id) {
        var row = new OutboxEvent();
        row.setEventId(java.util.UUID.randomUUID());
        row.setAggregateId(id);
        row.setEventType("VacancyClosed");
        try {
            row.setPayload(json.writeValueAsString(new VacancyClosedEvent(row.getEventId(), id, 1)));
        } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
            throw new IllegalStateException(ex);
        }
        outbox.save(row);
    }

    private VacancyDto toDto(Vacancy v) {
        return VacancyDto.builder()
                .id(v.getId()).title(v.getTitle()).description(v.getDescription())
                .requirements(v.getRequirements()).salaryFrom(v.getSalaryFrom())
                .salaryTo(v.getSalaryTo()).status(v.getStatus())
                .createdAt(v.getCreatedAt()).employerId(v.getEmployerId()).build();
    }
}
