package ru.sidey383.application.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.sidey383.application.enums.ApplicationStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "applications", uniqueConstraints=@UniqueConstraint(columnNames={"job_seeker_id", "vacancy_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Application {

    @Version
    private long version;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    @Column(nullable = false)
    private Long vacancyId;

    @Column(nullable = false)
    private Long resumeId;

    @Column(nullable = false)
    private Long jobSeekerId;

    @OneToOne(mappedBy = "application", cascade = CascadeType.ALL)
    private Offer offer;
}
