package ru.sidey383.recruiting.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.sidey383.recruiting.dto.ResumeDto;
import ru.sidey383.recruiting.entity.JobSeeker;
import ru.sidey383.recruiting.entity.Resume;
import ru.sidey383.recruiting.exception.ResourceNotFoundException;
import ru.sidey383.recruiting.infrastructure.S3FileStorageService;
import ru.sidey383.recruiting.repository.JobSeekerRepository;
import ru.sidey383.recruiting.repository.ResumeRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final S3FileStorageService s3FileStorageService;
    private final JobSeekerRepository jobSeekerRepository;

    public List<ResumeDto> getByJobSeeker(Long jobSeekerId) {
        return resumeRepository.findByJobSeekerId(jobSeekerId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ResumeDto upload(MultipartFile file, Long jobSeekerId) {
        JobSeeker jobSeeker = jobSeekerRepository.findById(jobSeekerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Соискатель с id=" + jobSeekerId + " не найден"));

        String fileId = s3FileStorageService.upload(file);

        Resume resume = new Resume();
        resume.setTitle(file.getOriginalFilename());
        resume.setFileId(fileId);
        resume.setOriginalFileName(file.getOriginalFilename());
        resume.setCreatedAt(LocalDateTime.now());
        resume.setJobSeeker(jobSeeker);

        return toDto(resumeRepository.save(resume));
    }

    private ResumeDto toDto(Resume resume) {
        return ResumeDto.builder()
                .id(resume.getId())
                .title(resume.getTitle())
                .originalFileName(resume.getOriginalFileName())
                .createdAt(resume.getCreatedAt())
                .jobSeekerId(resume.getJobSeeker().getId())
                .build();
    }
}
