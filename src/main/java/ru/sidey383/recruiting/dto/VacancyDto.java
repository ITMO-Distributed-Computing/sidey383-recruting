package ru.sidey383.recruiting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.sidey383.recruiting.enums.VacancyStatus;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VacancyDto {

    private Long id;
    private String title;
    private String description;
    private String requirements;
    private Integer salaryFrom;
    private Integer salaryTo;
    private VacancyStatus status;
    private LocalDateTime createdAt;
    private Long employerId;
}
