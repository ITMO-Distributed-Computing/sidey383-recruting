package ru.sidey383.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.sidey383.user.dto.JobSeekerDto;
import ru.sidey383.user.service.JobSeekerService;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/job-seekers")
@RequiredArgsConstructor
@Tag(name = "Job Seekers", description = "Job seeker management")
public class JobSeekerController {

    private final JobSeekerService jobSeekerService;

    @GetMapping
    @Operation(summary = "List job seekers")
    public CollectionModel<EntityModel<JobSeekerDto>> getAll() {
        List<EntityModel<JobSeekerDto>> models = jobSeekerService.getAll().stream()
                .map(this::toModel).toList();
        return CollectionModel.of(models,
                linkTo(methodOn(JobSeekerController.class).getAll()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job seeker by id")
    public EntityModel<JobSeekerDto> getById(@PathVariable Long id) {
        return toModel(jobSeekerService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register job seeker")
    public EntityModel<JobSeekerDto> create(@RequestBody JobSeekerDto dto) {
        return toModel(jobSeekerService.create(dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete job seeker")
    public void delete(@PathVariable Long id) {
        jobSeekerService.delete(id);
    }

    private EntityModel<JobSeekerDto> toModel(JobSeekerDto dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(JobSeekerController.class).getById(dto.getId())).withSelfRel(),
                linkTo(methodOn(JobSeekerController.class).getAll()).withRel("job-seekers"));
    }
}
