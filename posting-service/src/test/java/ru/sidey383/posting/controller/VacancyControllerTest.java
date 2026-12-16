package ru.sidey383.posting.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.sidey383.posting.dto.VacancyDto;
import ru.sidey383.posting.enums.VacancyStatus;
import ru.sidey383.posting.exception.ResourceNotFoundException;
import ru.sidey383.posting.service.VacancyService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VacancyController.class)
class VacancyControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean VacancyService vacancyService;

    private VacancyDto sampleDto() {
        return VacancyDto.builder()
                .id(1L).title("Java Dev").status(VacancyStatus.OPEN)
                .createdAt(LocalDateTime.now()).employerId(10L).build();
    }

    @Test
    void getAll_returnsOk() throws Exception {
        when(vacancyService.getAll(0, 50)).thenReturn(List.of(sampleDto()));
        mockMvc.perform(get("/vacancies").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.vacancyDtoList[0].title").value("Java Dev"));
    }

    @Test
    void getById_returnsOk() throws Exception {
        when(vacancyService.getById(1L)).thenReturn(sampleDto());
        mockMvc.perform(get("/vacancies/1").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Dev"));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(vacancyService.getById(99L)).thenThrow(new ResourceNotFoundException("not found"));
        mockMvc.perform(get("/vacancies/99").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_returnsCreated() throws Exception {
        when(vacancyService.create(any())).thenReturn(sampleDto());
        mockMvc.perform(post("/vacancies").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                VacancyDto.builder().title("Java Dev").employerId(10L).build())))
                .andExpect(status().isCreated());
    }

    @Test
    void patch_closesVacancy() throws Exception {
        VacancyDto closed = sampleDto();
        closed.setStatus(VacancyStatus.CLOSED);
        when(vacancyService.patch(eq(1L), any())).thenReturn(closed);
        mockMvc.perform(patch("/vacancies/1").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CLOSED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/vacancies/1").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNoContent());
    }
}
