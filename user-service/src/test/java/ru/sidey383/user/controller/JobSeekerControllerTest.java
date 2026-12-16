package ru.sidey383.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.sidey383.user.dto.JobSeekerDto;
import ru.sidey383.user.exception.ResourceNotFoundException;
import ru.sidey383.user.service.JobSeekerService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobSeekerController.class)
class JobSeekerControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean JobSeekerService jobSeekerService;

    private JobSeekerDto sampleDto() {
        return JobSeekerDto.builder()
                .id(1L).email("ivan@mail.ru").firstName("Ivan").lastName("Ivanov")
                .registeredAt(LocalDateTime.now()).build();
    }

    @Test
    void getAll_returnsOk() throws Exception {
        when(jobSeekerService.getAll()).thenReturn(List.of(sampleDto()));
        mockMvc.perform(get("/job-seekers").header("X-User-Id", "1").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.jobSeekerDtoList[0].firstName").value("Ivan"));
    }

    @Test
    void getById_returnsOk() throws Exception {
        when(jobSeekerService.getById(1L)).thenReturn(sampleDto());
        mockMvc.perform(get("/job-seekers/1").header("X-User-Id", "1").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ivan@mail.ru"));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(jobSeekerService.getById(99L)).thenThrow(new ResourceNotFoundException("not found"));
        mockMvc.perform(get("/job-seekers/99").header("X-User-Id", "1").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/job-seekers/1").header("X-User-Id", "1").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNoContent());
    }

    @Test
    void create_returnsCreated() throws Exception {
        JobSeekerDto input = JobSeekerDto.builder().email("ivan@mail.ru")
                .firstName("Ivan").lastName("Ivanov").build();
        when(jobSeekerService.create(any())).thenReturn(sampleDto());
        mockMvc.perform(post("/job-seekers").header("X-User-Id", "1").header("X-User-Role", "JOB_SEEKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated());
    }
}
