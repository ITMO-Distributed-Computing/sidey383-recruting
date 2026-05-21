package ru.sidey383.posting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.posting.entity.Resume;

import java.util.List;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByJobSeekerId(Long jobSeekerId);
}
