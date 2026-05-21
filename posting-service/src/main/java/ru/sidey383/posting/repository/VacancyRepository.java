package ru.sidey383.posting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.posting.entity.Vacancy;
import ru.sidey383.posting.enums.VacancyStatus;

import java.util.List;

public interface VacancyRepository extends JpaRepository<Vacancy, Long> {
    List<Vacancy> findByEmployerId(Long employerId);
    List<Vacancy> findByStatus(VacancyStatus status);
}
