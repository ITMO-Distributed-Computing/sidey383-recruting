package ru.sidey383.application.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.sidey383.application.dto.ApplicationDto;
import ru.sidey383.application.dto.OfferDto;
import ru.sidey383.application.service.ApplicationService;
import ru.sidey383.application.service.OfferService;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Applications for vacancies")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final OfferService offerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Apply for vacancy")
    public EntityModel<ApplicationDto> apply(@RequestBody ApplicationDto dto) {
        return toModel(applicationService.apply(dto.getVacancyId(), dto.getResumeId(), ru.sidey383.platform.Actor.current().id()));
    }

    @GetMapping("/by-vacancy/{vacancyId}")
    @Operation(summary = "List applications by vacancy")
    public CollectionModel<EntityModel<ApplicationDto>> getByVacancy(@PathVariable Long vacancyId) {
        List<EntityModel<ApplicationDto>> models = applicationService.getByVacancy(vacancyId).stream()
                .map(this::toModel).toList();
        return CollectionModel.of(models,
                linkTo(methodOn(ApplicationController.class).getByVacancy(vacancyId)).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get application by id")
    public EntityModel<ApplicationDto> getById(@PathVariable Long id) {
        return toModel(applicationService.getById(id));
    }

    @PostMapping("/{id}/offers")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Send offer for application")
    public EntityModel<OfferDto> sendOffer(@PathVariable Long id, @RequestBody OfferDto dto) {
        return toOfferModel(offerService.sendOffer(id, dto));
    }

    @GetMapping("/{id}/resume")
    public ru.sidey383.application.infrastructure.PostingClient.ResumeInfo resume(@PathVariable Long id) {
        return applicationService.getResume(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Withdraw application")
    public void delete(@PathVariable Long id) {
        applicationService.delete(id);
    }

    private EntityModel<ApplicationDto> toModel(ApplicationDto dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(ApplicationController.class).getById(dto.getId())).withSelfRel(),
                linkTo(methodOn(ApplicationController.class).getByVacancy(dto.getVacancyId())).withRel("vacancy-applications"));
    }

    private EntityModel<OfferDto> toOfferModel(OfferDto dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(OfferController.class).getById(dto.getId())).withSelfRel());
    }
}
