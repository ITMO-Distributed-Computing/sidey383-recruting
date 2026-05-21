package ru.sidey383.application.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.sidey383.application.dto.OfferDto;
import ru.sidey383.application.dto.OfferResponseDto;
import ru.sidey383.application.service.OfferService;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/offers")
@RequiredArgsConstructor
@Tag(name = "Offers", description = "Offers and responses")
public class OfferController {

    private final OfferService offerService;

    @GetMapping("/{id}")
    @Operation(summary = "Get offer by id")
    public EntityModel<OfferDto> getById(@PathVariable Long id) {
        return toModel(offerService.getById(id));
    }

    @GetMapping("/by-job-seeker/{jobSeekerId}")
    @Operation(summary = "List invitations for jobseeker")
    public CollectionModel<EntityModel<OfferDto>> getForJobSeeker(@PathVariable Long jobSeekerId) {
        List<EntityModel<OfferDto>> models = offerService.getOffersForJobSeeker(jobSeekerId).stream()
                .map(this::toModel).toList();
        return CollectionModel.of(models,
                linkTo(methodOn(OfferController.class).getForJobSeeker(jobSeekerId)).withSelfRel());
    }

    @PostMapping("/{id}/respond")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Respond to offer")
    public EntityModel<OfferResponseDto> respond(@PathVariable Long id, @RequestBody OfferResponseDto dto) {
        OfferResponseDto response = offerService.respond(id, dto);
        return EntityModel.of(response,
                linkTo(methodOn(OfferController.class).getById(id)).withRel("offer"));
    }

    private EntityModel<OfferDto> toModel(OfferDto dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(OfferController.class).getById(dto.getId())).withSelfRel());
    }
}
