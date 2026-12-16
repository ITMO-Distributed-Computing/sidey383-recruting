package ru.sidey383.application.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.sidey383.application.dto.ApplicationDto;
import ru.sidey383.application.dto.OfferDto;
import ru.sidey383.application.enums.ApplicationStatus;
import ru.sidey383.application.enums.OfferType;
import ru.sidey383.application.exception.ConflictException;
import ru.sidey383.application.exception.ResourceNotFoundException;
import ru.sidey383.application.service.ApplicationService;
import ru.sidey383.application.service.OfferService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApplicationController.class)
class ApplicationControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean ApplicationService applicationService;
    @MockBean OfferService offerService;

    private ApplicationDto sampleApp() {
        return ApplicationDto.builder()
                .id(1L).vacancyId(5L).resumeId(2L).jobSeekerId(3L)
                .status(ApplicationStatus.PENDING).createdAt(LocalDateTime.now()).build();
    }

    @Test
    void apply_returnsCreated() throws Exception {
        ApplicationDto input = ApplicationDto.builder().vacancyId(5L).resumeId(2L).jobSeekerId(3L).build();
        when(applicationService.apply(5L, 2L, 3L)).thenReturn(sampleApp());
        mockMvc.perform(post("/applications").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void apply_duplicate_returns409() throws Exception {
        ApplicationDto input = ApplicationDto.builder().vacancyId(5L).resumeId(2L).jobSeekerId(3L).build();
        when(applicationService.apply(5L, 2L, 3L)).thenThrow(new ConflictException("duplicate"));
        mockMvc.perform(post("/applications").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isConflict());
    }

    @Test
    void getByVacancy_returnsOk() throws Exception {
        when(applicationService.getByVacancy(5L)).thenReturn(List.of(sampleApp()));
        mockMvc.perform(get("/applications/by-vacancy/5").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk());
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(applicationService.getById(99L)).thenThrow(new ResourceNotFoundException("not found"));
        mockMvc.perform(get("/applications/99").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/applications/1").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNoContent());
    }

    @Test
    void sendOffer_returnsCreated() throws Exception {
        OfferDto offerInput = OfferDto.builder().type(OfferType.INVITE).message("We invite you").build();
        OfferDto offerResult = OfferDto.builder().id(1L).type(OfferType.INVITE)
                .isRead(false).applicationId(1L).createdAt(LocalDateTime.now()).build();
        when(offerService.sendOffer(eq(1L), any())).thenReturn(offerResult);
        mockMvc.perform(post("/applications/1/offers").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(offerInput)))
                .andExpect(status().isCreated());
    }
}
