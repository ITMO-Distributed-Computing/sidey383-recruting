package ru.sidey383.application.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.sidey383.application.dto.OfferDto;
import ru.sidey383.application.dto.OfferResponseDto;
import ru.sidey383.application.enums.OfferType;
import ru.sidey383.application.enums.ResponseType;
import ru.sidey383.application.exception.ResourceNotFoundException;
import ru.sidey383.application.service.OfferService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OfferController.class)
class OfferControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean OfferService offerService;

    private OfferDto sampleOffer() {
        return OfferDto.builder().id(1L).type(OfferType.INVITE)
                .isRead(false).applicationId(1L).createdAt(LocalDateTime.now()).build();
    }

    @Test
    void getById_returnsOk() throws Exception {
        when(offerService.getById(1L)).thenReturn(sampleOffer());
        mockMvc.perform(get("/offers/1").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("INVITE"));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(offerService.getById(99L)).thenThrow(new ResourceNotFoundException("not found"));
        mockMvc.perform(get("/offers/99").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getForJobSeeker_returnsOk() throws Exception {
        when(offerService.getOffersForJobSeeker(3L)).thenReturn(List.of(sampleOffer()));
        mockMvc.perform(get("/offers/by-job-seeker/3").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.offerDtoList[0].type").value("INVITE"));
    }

    @Test
    void respond_returnsCreated() throws Exception {
        OfferResponseDto input = OfferResponseDto.builder().type(ResponseType.ACCEPT).message("Accepted").build();
        OfferResponseDto result = OfferResponseDto.builder().id(1L).type(ResponseType.ACCEPT)
                .offerId(1L).createdAt(LocalDateTime.now()).build();
        when(offerService.respond(eq(1L), any())).thenReturn(result);
        mockMvc.perform(post("/offers/1/respond").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated());
    }
}
