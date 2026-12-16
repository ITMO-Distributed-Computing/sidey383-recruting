package ru.sidey383.application.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.application.entity.ProcessedEvent;
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, java.util.UUID> {}
