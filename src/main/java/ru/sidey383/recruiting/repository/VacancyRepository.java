package ru.sidey383.recruiting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.recruiting.entity.Vacancy;
import ru.sidey383.recruiting.enums.VacancyStatus;

import java.util.List;

public interface VacancyRepository extends JpaRepository<Vacancy, Long> {

    List<Vacancy> findByEmployerId(Long employerId);

    List<Vacancy> findByStatus(VacancyStatus status);
}
