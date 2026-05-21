package ru.sidey383.recruiting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.sidey383.recruiting.enums.ApplicationStatus;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDto {

    private Long id;
    private LocalDateTime createdAt;
    private ApplicationStatus status;
    private Long vacancyId;
    private Long resumeId;
    private Long jobSeekerId;
}
