package ru.sidey383.posting.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.sidey383.posting.dto.ResumeDto;
import ru.sidey383.posting.entity.Resume;
import ru.sidey383.posting.exception.ResourceNotFoundException;
import ru.sidey383.posting.infrastructure.S3FileStorageService;
import ru.sidey383.posting.repository.ResumeRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final S3FileStorageService s3FileStorageService;

    public List<ResumeDto> getByJobSeeker(Long jobSeekerId) {
        return resumeRepository.findByJobSeekerId(jobSeekerId).stream().map(this::toDto).toList();
    }

    public ResumeDto getById(Long id) {
        return toDto(resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume with id=" + id + " not found")));
    }

    @org.springframework.transaction.annotation.Transactional
    public void delete(Long id) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume with id=" + id + " not found"));
        ru.sidey383.platform.Actor.current().requireRole("JOB_SEEKER");
        ru.sidey383.platform.Actor.current().requireOwner(resume.getJobSeekerId());
        s3FileStorageService.delete(resume.getFileId());
        resumeRepository.deleteById(id);
    }

    @org.springframework.transaction.annotation.Transactional
    public ResumeDto upload(MultipartFile file, Long jobSeekerId) {
        ru.sidey383.platform.Actor.current().requireRole("JOB_SEEKER");
        ru.sidey383.platform.Actor.current().requireOwner(jobSeekerId);
        if (file.isEmpty()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Empty resume");
        String fileId = s3FileStorageService.upload(file);

        Resume resume = new Resume();
        resume.setTitle(file.getOriginalFilename());
        resume.setFileId(fileId);
        resume.setOriginalFileName(file.getOriginalFilename());
        resume.setCreatedAt(LocalDateTime.now());
        resume.setJobSeekerId(jobSeekerId);

        return toDto(resumeRepository.save(resume));
    }

    private ResumeDto toDto(Resume r) {
        return ResumeDto.builder()
                .id(r.getId()).title(r.getTitle())
                .originalFileName(r.getOriginalFileName())
                .downloadUrl(s3FileStorageService.getDownloadUrl(r.getFileId()))
                .createdAt(r.getCreatedAt()).jobSeekerId(r.getJobSeekerId()).build();
    }
}
