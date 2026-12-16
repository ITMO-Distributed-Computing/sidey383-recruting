package ru.sidey383.application.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.application.entity.ClosedVacancy;
public interface ClosedVacancyRepository extends JpaRepository<ClosedVacancy, Long> {}
