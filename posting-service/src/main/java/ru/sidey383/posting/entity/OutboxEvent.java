package ru.sidey383.posting.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="outbox_events") @Getter @Setter
public class OutboxEvent {
    @Id private UUID eventId;
    @Column(nullable=false) private Long aggregateId;
    @Column(nullable=false) private String eventType;
    @Column(nullable=false, columnDefinition="TEXT") private String payload;
    private Instant publishedAt;
}
