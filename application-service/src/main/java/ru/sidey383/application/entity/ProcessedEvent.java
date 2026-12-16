package ru.sidey383.application.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="processed_events") @Getter @NoArgsConstructor
public class ProcessedEvent {
    @Id private UUID eventId;
    @Column(nullable=false) private Instant processedAt;
    public ProcessedEvent(UUID id) { eventId=id; processedAt=Instant.now(); }
}
