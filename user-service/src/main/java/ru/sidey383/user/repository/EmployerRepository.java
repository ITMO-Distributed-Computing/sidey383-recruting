package ru.sidey383.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.user.entity.Employer;

public interface EmployerRepository extends JpaRepository<Employer, Long> {
}
