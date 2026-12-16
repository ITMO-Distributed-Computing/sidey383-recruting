package ru.sidey383.posting.repository;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import ru.sidey383.posting.entity.OutboxEvent;
import java.util.*;
public interface OutboxRepository extends JpaRepository<OutboxEvent, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from OutboxEvent e where e.publishedAt is null order by e.eventId")
    List<OutboxEvent> pending(Pageable page);
}
