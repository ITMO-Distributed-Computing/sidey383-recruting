package ru.sidey383.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.sidey383.application.enums.ResponseType;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferResponseDto {
    private Long id;
    private String message;
    private ResponseType type;
    private LocalDateTime createdAt;
    private Long offerId;
}
