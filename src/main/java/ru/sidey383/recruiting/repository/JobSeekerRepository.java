package ru.sidey383.recruiting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.recruiting.entity.JobSeeker;

public interface JobSeekerRepository extends JpaRepository<JobSeeker, Long> {
}
