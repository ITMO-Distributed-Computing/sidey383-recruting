package ru.sidey383.posting.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.sidey383.posting.dto.ResumeDto;
import ru.sidey383.posting.service.ResumeService;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/resumes")
@RequiredArgsConstructor
@Tag(name = "Resumes", description = "Resume management")
public class ResumeController {

    private final ResumeService resumeService;

    @GetMapping("/{id}")
    @Operation(summary = "Get resume by id")
    public EntityModel<ResumeDto> getById(@PathVariable Long id) {
        var resume = resumeService.getById(id);
        ru.sidey383.platform.Actor.current().requireOwner(resume.getJobSeekerId());
        return toModel(resume);
    }

    @GetMapping("/by-job-seeker/{jobSeekerId}")
    @Operation(summary = "List resumes for job seeker")
    public CollectionModel<EntityModel<ResumeDto>> getByJobSeeker(@PathVariable Long jobSeekerId) {
        ru.sidey383.platform.Actor.current().requireOwner(jobSeekerId);
        List<EntityModel<ResumeDto>> models = resumeService.getByJobSeeker(jobSeekerId).stream()
                .map(this::toModel).toList();
        return CollectionModel.of(models,
                linkTo(methodOn(ResumeController.class).getByJobSeeker(jobSeekerId)).withSelfRel());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete resume")
    public void delete(@PathVariable Long id) {
        resumeService.delete(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload resume")
    public EntityModel<ResumeDto> upload(@RequestParam("file") MultipartFile file,
                                         @RequestParam(value="jobSeekerId", required=false) Long jobSeekerId) {
        return toModel(resumeService.upload(file, ru.sidey383.platform.Actor.current().id()));
    }

    private EntityModel<ResumeDto> toModel(ResumeDto dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(ResumeController.class).getById(dto.getId())).withSelfRel(),
                linkTo(methodOn(ResumeController.class).getByJobSeeker(dto.getJobSeekerId())).withRel("by-job-seeker"));
    }
}
