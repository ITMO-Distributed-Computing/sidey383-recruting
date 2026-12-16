package ru.sidey383.posting.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.sidey383.posting.dto.VacancyDto;
import ru.sidey383.posting.service.VacancyService;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/vacancies")
@RequiredArgsConstructor
@Tag(name = "Vacancies", description = "Vacancy management")
public class VacancyController {

    private final VacancyService vacancyService;

    @GetMapping
    @Operation(summary = "List all vacancies")
    public CollectionModel<EntityModel<VacancyDto>> getAll(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="50") int size) {
        List<EntityModel<VacancyDto>> models = vacancyService.getAll(page, size).stream()
                .map(this::toModel).toList();
        return CollectionModel.of(models,
                linkTo(methodOn(VacancyController.class).getAll(page, size)).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get vacancy by id")
    public EntityModel<VacancyDto> getById(@PathVariable Long id) {
        return toModel(vacancyService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create vacancy")
    public EntityModel<VacancyDto> create(@RequestBody VacancyDto dto) {
        dto.setEmployerId(ru.sidey383.platform.Actor.current().id());
        return toModel(vacancyService.create(dto));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update vacancy fields (e.g. status: CLOSED)")
    public EntityModel<VacancyDto> patch(@PathVariable Long id, @RequestBody VacancyDto dto) {
        return toModel(vacancyService.patch(id, dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete vacancy")
    public void delete(@PathVariable Long id) {
        vacancyService.delete(id);
    }

    private EntityModel<VacancyDto> toModel(VacancyDto dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(VacancyController.class).getById(dto.getId())).withSelfRel(),
                linkTo(methodOn(VacancyController.class).getAll(0, 50)).withRel("vacancies"));
    }
}
