package ru.sidey383.application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.application.entity.Application;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByVacancyId(Long vacancyId);
    List<Application> findByJobSeekerIdAndVacancyId(Long jobSeekerId, Long vacancyId);
}
