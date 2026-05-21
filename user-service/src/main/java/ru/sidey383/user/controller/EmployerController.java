package ru.sidey383.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.sidey383.user.dto.EmployerDto;
import ru.sidey383.user.service.EmployerService;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/employers")
@RequiredArgsConstructor
@Tag(name = "Employers", description = "Employer management")
public class EmployerController {

    private final EmployerService employerService;

    @GetMapping
    @Operation(summary = "List employers")
    public CollectionModel<EntityModel<EmployerDto>> getAll() {
        List<EntityModel<EmployerDto>> models = employerService.getAll().stream()
                .map(this::toModel).toList();
        return CollectionModel.of(models,
                linkTo(methodOn(EmployerController.class).getAll()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employer by id")
    public EntityModel<EmployerDto> getById(@PathVariable Long id) {
        return toModel(employerService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register employer")
    public EntityModel<EmployerDto> create(@RequestBody EmployerDto dto) {
        return toModel(employerService.create(dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete employer")
    public void delete(@PathVariable Long id) {
        employerService.delete(id);
    }

    private EntityModel<EmployerDto> toModel(EmployerDto dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(EmployerController.class).getById(dto.getId())).withSelfRel(),
                linkTo(methodOn(EmployerController.class).getAll()).withRel("employers"));
    }
}
