package ru.sidey383.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.user.entity.JobSeeker;

public interface JobSeekerRepository extends JpaRepository<JobSeeker, Long> {
}
