package ru.sidey383.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.sidey383.application.enums.OfferType;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferDto {
    private Long id;
    private String message;
    private OfferType type;
    private Boolean isRead;
    private LocalDateTime createdAt;
    private Long applicationId;
}
