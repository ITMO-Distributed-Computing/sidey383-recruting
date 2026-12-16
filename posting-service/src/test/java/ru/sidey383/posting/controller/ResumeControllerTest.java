package ru.sidey383.posting.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import ru.sidey383.posting.dto.ResumeDto;
import ru.sidey383.posting.exception.ResourceNotFoundException;
import ru.sidey383.posting.service.ResumeService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ResumeController.class)
class ResumeControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean ResumeService resumeService;

    private ResumeDto sampleDto() {
        return ResumeDto.builder()
                .id(1L).title("cv.pdf").originalFileName("cv.pdf")
                .downloadUrl("http://minio:9000/bucket/key")
                .jobSeekerId(3L).createdAt(LocalDateTime.now()).build();
    }

    @Test
    void getById_returnsOk() throws Exception {
        when(resumeService.getById(1L)).thenReturn(sampleDto());
        mockMvc.perform(get("/resumes/1").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("cv.pdf"));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(resumeService.getById(99L)).thenThrow(new ResourceNotFoundException("not found"));
        mockMvc.perform(get("/resumes/99").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getByJobSeeker_returnsOk() throws Exception {
        when(resumeService.getByJobSeeker(3L)).thenReturn(List.of(sampleDto()));
        mockMvc.perform(get("/resumes/by-job-seeker/3").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.resumeDtoList[0].title").value("cv.pdf"));
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/resumes/1").header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isNoContent());
    }

    @Test
    void upload_returnsCreated() throws Exception {
        when(resumeService.upload(any(), eq(3L))).thenReturn(sampleDto());
        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf",
                MediaType.APPLICATION_PDF_VALUE, "pdf content".getBytes());
        mockMvc.perform(multipart("/resumes").file(file).header("X-User-Id", "3").header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isCreated());
    }
}
