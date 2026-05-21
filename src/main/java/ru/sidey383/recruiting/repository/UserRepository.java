package ru.sidey383.recruiting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.recruiting.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
}
