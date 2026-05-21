package ru.sidey383.recruiting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.recruiting.entity.Application;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByVacancyId(Long vacancyId);

    List<Application> findByJobSeekerIdAndVacancyId(Long jobSeekerId, Long vacancyId);
}
