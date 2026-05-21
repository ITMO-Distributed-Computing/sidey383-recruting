package ru.sidey383.recruiting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.recruiting.entity.Employer;

public interface EmployerRepository extends JpaRepository<Employer, Long> {
}
