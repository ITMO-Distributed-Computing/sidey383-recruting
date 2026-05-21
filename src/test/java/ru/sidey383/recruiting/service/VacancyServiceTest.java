package ru.sidey383.recruiting.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sidey383.recruiting.dto.VacancyDto;
import ru.sidey383.recruiting.entity.Employer;
import ru.sidey383.recruiting.entity.Vacancy;
import ru.sidey383.recruiting.enums.VacancyStatus;
import ru.sidey383.recruiting.exception.ResourceNotFoundException;
import ru.sidey383.recruiting.repository.EmployerRepository;
import ru.sidey383.recruiting.repository.VacancyRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VacancyServiceTest {

    @Mock
    private VacancyRepository vacancyRepository;

    @Mock
    private EmployerRepository employerRepository;

    @InjectMocks
    private VacancyService vacancyService;

    private Employer buildEmployer(Long id) {
        Employer employer = new Employer();
        employer.setId(id);
        employer.setEmail("employer@test.com");
        employer.setPassword("pass");
        employer.setRegisteredAt(LocalDateTime.now());
        employer.setCompanyName("Test Company");
        return employer;
    }

    private Vacancy buildVacancy(Long id, Employer employer) {
        Vacancy vacancy = new Vacancy();
        vacancy.setId(id);
        vacancy.setTitle("Java Developer");
        vacancy.setDescription("Description");
        vacancy.setRequirements("Requirements");
        vacancy.setSalaryFrom(100000);
        vacancy.setSalaryTo(200000);
        vacancy.setStatus(VacancyStatus.OPEN);
        vacancy.setCreatedAt(LocalDateTime.now());
        vacancy.setEmployer(employer);
        return vacancy;
    }

    @Test
    void getAll_returnsAllVacancies() {
        Employer employer = buildEmployer(1L);
        Vacancy vacancy = buildVacancy(1L, employer);
        when(vacancyRepository.findAll()).thenReturn(List.of(vacancy));

        List<VacancyDto> result = vacancyService.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Java Developer");
        verify(vacancyRepository).findAll();
    }

    @Test
    void getById_existingId_returnsVacancy() {
        Employer employer = buildEmployer(1L);
        Vacancy vacancy = buildVacancy(1L, employer);
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));

        VacancyDto result = vacancyService.getById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Java Developer");
    }

    @Test
    void getById_nonExistingId_throwsNotFoundException() {
        when(vacancyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vacancyService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_validDto_savesAndReturnsVacancy() {
        Employer employer = buildEmployer(1L);
        when(employerRepository.findById(1L)).thenReturn(Optional.of(employer));

        Vacancy saved = buildVacancy(10L, employer);
        when(vacancyRepository.save(any(Vacancy.class))).thenReturn(saved);

        VacancyDto dto = VacancyDto.builder()
                .title("Java Developer")
                .description("Description")
                .requirements("Requirements")
                .salaryFrom(100000)
                .salaryTo(200000)
                .build();

        VacancyDto result = vacancyService.create(dto, 1L);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getStatus()).isEqualTo(VacancyStatus.OPEN);
        verify(vacancyRepository).save(any(Vacancy.class));
    }

    @Test
    void close_setsStatusClosed() {
        Employer employer = buildEmployer(1L);
        Vacancy vacancy = buildVacancy(1L, employer);
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));

        Vacancy closed = buildVacancy(1L, employer);
        closed.setStatus(VacancyStatus.CLOSED);
        when(vacancyRepository.save(any(Vacancy.class))).thenReturn(closed);

        VacancyDto result = vacancyService.close(1L, 1L);

        assertThat(result.getStatus()).isEqualTo(VacancyStatus.CLOSED);
        verify(vacancyRepository).save(any(Vacancy.class));
    }
}
