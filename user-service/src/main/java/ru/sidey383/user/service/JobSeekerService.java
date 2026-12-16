package ru.sidey383.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.sidey383.user.dto.JobSeekerDto;
import ru.sidey383.user.entity.JobSeeker;
import ru.sidey383.user.exception.ResourceNotFoundException;
import ru.sidey383.user.repository.JobSeekerRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobSeekerService {

    private final JobSeekerRepository jobSeekerRepository;
    private final PasswordEncoder passwordEncoder;

    public List<JobSeekerDto> getAll() {
        return jobSeekerRepository.findAll().stream().map(this::toDto).toList();
    }

    public JobSeekerDto getById(Long id) {
        return toDto(jobSeekerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job seeker with id=" + id + " not found")));
    }

    public JobSeekerDto create(JobSeekerDto dto) {
        JobSeeker js = new JobSeeker();
        js.setEmail(dto.getEmail());
        js.setPassword(passwordEncoder.encode(dto.getPassword()));
        js.setRegisteredAt(LocalDateTime.now());
        js.setFirstName(dto.getFirstName());
        js.setLastName(dto.getLastName());
        js.setPhone(dto.getPhone());
        return toDto(jobSeekerRepository.save(js));
    }

    public void delete(Long id) {
        ru.sidey383.platform.Actor.current().requireRole("JOB_SEEKER");
        ru.sidey383.platform.Actor.current().requireOwner(id);
        if (!jobSeekerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Job seeker with id=" + id + " not found");
        }
        jobSeekerRepository.deleteById(id);
    }

    private JobSeekerDto toDto(JobSeeker js) {
        return JobSeekerDto.builder()
                .id(js.getId())
                .email(js.getEmail())
                .registeredAt(js.getRegisteredAt())
                .password(null)
                .firstName(js.getFirstName())
                .lastName(js.getLastName())
                .phone(js.getPhone())
                .build();
    }
}
