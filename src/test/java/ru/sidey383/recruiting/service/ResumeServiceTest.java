package ru.sidey383.recruiting.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import ru.sidey383.recruiting.dto.ResumeDto;
import ru.sidey383.recruiting.entity.JobSeeker;
import ru.sidey383.recruiting.entity.Resume;
import ru.sidey383.recruiting.infrastructure.S3FileStorageService;
import ru.sidey383.recruiting.repository.JobSeekerRepository;
import ru.sidey383.recruiting.repository.ResumeRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResumeServiceTest {

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private S3FileStorageService s3FileStorageService;

    @Mock
    private JobSeekerRepository jobSeekerRepository;

    @InjectMocks
    private ResumeService resumeService;

    private JobSeeker buildJobSeeker(Long id) {
        JobSeeker jobSeeker = new JobSeeker();
        jobSeeker.setId(id);
        jobSeeker.setEmail("seeker@test.com");
        jobSeeker.setPassword("pass");
        jobSeeker.setRegisteredAt(LocalDateTime.now());
        jobSeeker.setFirstName("Ivan");
        jobSeeker.setLastName("Ivanov");
        return jobSeeker;
    }

    private Resume buildResume(Long id, JobSeeker jobSeeker) {
        Resume resume = new Resume();
        resume.setId(id);
        resume.setTitle("resume.pdf");
        resume.setFileId("file-uuid-123");
        resume.setOriginalFileName("resume.pdf");
        resume.setCreatedAt(LocalDateTime.now());
        resume.setJobSeeker(jobSeeker);
        return resume;
    }

    @Test
    void getByJobSeeker_returnsResumes() {
        JobSeeker jobSeeker = buildJobSeeker(1L);
        Resume resume = buildResume(1L, jobSeeker);

        when(resumeRepository.findByJobSeekerId(1L)).thenReturn(List.of(resume));

        List<ResumeDto> result = resumeService.getByJobSeeker(1L);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getOriginalFileName()).isEqualTo("resume.pdf");
        verify(resumeRepository).findByJobSeekerId(1L);
    }

    @Test
    void upload_savesResumeWithFileId() {
        JobSeeker jobSeeker = buildJobSeeker(1L);
        Resume saved = buildResume(1L, jobSeeker);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                "PDF content".getBytes()
        );

        when(jobSeekerRepository.findById(1L)).thenReturn(Optional.of(jobSeeker));
        when(s3FileStorageService.upload(file)).thenReturn("file-uuid-123");
        when(resumeRepository.save(any(Resume.class))).thenReturn(saved);

        ResumeDto result = resumeService.upload(file, 1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getOriginalFileName()).isEqualTo("resume.pdf");
        assertThat(result.getJobSeekerId()).isEqualTo(1L);
        verify(s3FileStorageService).upload(file);
        verify(resumeRepository).save(any(Resume.class));
    }
}
