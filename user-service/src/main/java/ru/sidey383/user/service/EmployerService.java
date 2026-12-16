package ru.sidey383.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.sidey383.user.dto.EmployerDto;
import ru.sidey383.user.entity.Employer;
import ru.sidey383.user.exception.ResourceNotFoundException;
import ru.sidey383.user.repository.EmployerRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployerService {

    private final EmployerRepository employerRepository;
    private final PasswordEncoder passwordEncoder;

    public List<EmployerDto> getAll() {
        return employerRepository.findAll().stream().map(this::toDto).toList();
    }

    public EmployerDto getById(Long id) {
        return toDto(employerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employer with id=" + id + " not found")));
    }

    public EmployerDto create(EmployerDto dto) {
        Employer employer = new Employer();
        employer.setEmail(dto.getEmail());
        employer.setPassword(passwordEncoder.encode(dto.getPassword()));
        employer.setRegisteredAt(LocalDateTime.now());
        employer.setCompanyName(dto.getCompanyName());
        employer.setCompanyDescription(dto.getCompanyDescription());
        employer.setContactPhone(dto.getContactPhone());
        return toDto(employerRepository.save(employer));
    }

    public void delete(Long id) {
        ru.sidey383.platform.Actor.current().requireRole("EMPLOYER");
        ru.sidey383.platform.Actor.current().requireOwner(id);
        if (!employerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employer with id=" + id + " not found");
        }
        employerRepository.deleteById(id);
    }

    private EmployerDto toDto(Employer e) {
        return EmployerDto.builder()
                .id(e.getId())
                .email(e.getEmail())
                .registeredAt(e.getRegisteredAt())
                .password(null)
                .companyName(e.getCompanyName())
                .companyDescription(e.getCompanyDescription())
                .contactPhone(e.getContactPhone())
                .build();
    }
}
