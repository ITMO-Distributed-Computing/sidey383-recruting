package ru.sidey383.posting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeDto {
    private Long id;
    private String title;
    private String originalFileName;
    private String downloadUrl;
    private LocalDateTime createdAt;
    private Long jobSeekerId;
}
