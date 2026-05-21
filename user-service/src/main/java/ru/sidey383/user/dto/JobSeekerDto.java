package ru.sidey383.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobSeekerDto {
    private Long id;
    private String email;
    private String password;
    private LocalDateTime registeredAt;
    private String firstName;
    private String lastName;
    private String phone;
}
