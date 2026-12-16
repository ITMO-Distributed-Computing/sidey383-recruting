package ru.sidey383.posting.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.sidey383.posting.repository.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController @RequestMapping("/internal") @RequiredArgsConstructor
public class InternalPostingController {
    private final VacancyRepository vacancies;
    private final ru.sidey383.posting.service.ResumeService resumes;
    public record VacancyInfo(Long id, Long employerId, String status) {}
    public record ResumeInfo(Long id, Long jobSeekerId, String downloadUrl) {}
    @GetMapping("/vacancies/{id}")
    public VacancyInfo vacancy(@PathVariable Long id) {
        var v = vacancies.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new VacancyInfo(v.getId(), v.getEmployerId(), v.getStatus().name());
    }
    @GetMapping("/resumes/{id}")
    public ResumeInfo resume(@PathVariable Long id) {
        var r = resumes.getById(id);
        return new ResumeInfo(r.getId(), r.getJobSeekerId(), r.getDownloadUrl());
    }
}
