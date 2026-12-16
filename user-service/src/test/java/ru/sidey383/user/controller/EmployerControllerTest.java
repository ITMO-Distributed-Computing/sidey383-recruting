package ru.sidey383.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.sidey383.user.dto.EmployerDto;
import ru.sidey383.user.exception.ResourceNotFoundException;
import ru.sidey383.user.service.EmployerService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployerController.class)
class EmployerControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean EmployerService employerService;

    private EmployerDto sampleDto() {
        return EmployerDto.builder()
                .id(1L).email("hr@company.ru").companyName("Acme")
                .registeredAt(LocalDateTime.now()).build();
    }

    @Test
    void getAll_returnsOk() throws Exception {
        when(employerService.getAll()).thenReturn(List.of(sampleDto()));
        mockMvc.perform(get("/employers").header("X-User-Id", "1").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.employerDtoList[0].companyName").value("Acme"));
    }

    @Test
    void getById_returnsOk() throws Exception {
        when(employerService.getById(1L)).thenReturn(sampleDto());
        mockMvc.perform(get("/employers/1").header("X-User-Id", "1").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("hr@company.ru"));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(employerService.getById(99L)).thenThrow(new ResourceNotFoundException("not found"));
        mockMvc.perform(get("/employers/99").header("X-User-Id", "1").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/employers/1").header("X-User-Id", "1").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNoContent());
    }

    @Test
    void create_returnsCreated() throws Exception {
        EmployerDto input = EmployerDto.builder().email("hr@company.ru").companyName("Acme").build();
        when(employerService.create(any())).thenReturn(sampleDto());
        mockMvc.perform(post("/employers").header("X-User-Id", "1").header("X-User-Role", "JOB_SEEKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }
}
