package ru.sidey383.application.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="closed_vacancies") @Getter @NoArgsConstructor
public class ClosedVacancy {
    @Id private Long vacancyId;
    public ClosedVacancy(Long id) { vacancyId=id; }
}
