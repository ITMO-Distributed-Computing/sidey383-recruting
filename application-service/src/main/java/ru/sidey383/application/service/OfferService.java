package ru.sidey383.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sidey383.application.dto.OfferDto;
import ru.sidey383.application.dto.OfferResponseDto;
import ru.sidey383.application.entity.Application;
import ru.sidey383.application.entity.Offer;
import ru.sidey383.application.entity.OfferResponse;
import ru.sidey383.application.enums.ApplicationStatus;
import ru.sidey383.application.exception.ConflictException;
import ru.sidey383.application.exception.ResourceNotFoundException;
import ru.sidey383.application.repository.ApplicationRepository;
import ru.sidey383.application.repository.OfferRepository;
import ru.sidey383.application.repository.OfferResponseRepository;

import ru.sidey383.platform.Actor;
import ru.sidey383.application.infrastructure.PostingClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

@Transactional(readOnly=true)
@Service
@RequiredArgsConstructor
public class OfferService {

    private final OfferRepository offerRepository;
    private final PostingClient postings;
    private final OfferResponseRepository offerResponseRepository;
    private final ApplicationRepository applicationRepository;

    @Transactional
    public OfferDto sendOffer(Long applicationId, OfferDto dto) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application with id=" + applicationId + " not found"));

        Actor.current().requireRole("EMPLOYER");
        var vacancy = postings.vacancy(application.getVacancyId());
        Actor.current().requireOwner(vacancy.employerId());
        if (!"OPEN".equals(vacancy.status())) throw new ConflictException("Vacancy is closed");
        if (application.getStatus() != ApplicationStatus.PENDING) throw new ConflictException("Application is not pending");
        if (dto.getType() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Offer type is required");
        offerRepository.findByApplicationId(applicationId).ifPresent(existing -> {
            throw new ConflictException("Application already has an offer");
        });

        Offer offer = new Offer();
        offer.setMessage(dto.getMessage());
        offer.setType(dto.getType());
        offer.setIsRead(false);
        offer.setCreatedAt(LocalDateTime.now());
        offer.setApplication(application);

        Offer saved = offerRepository.save(offer);

        application.setStatus(ApplicationStatus.RESPONDED);
        applicationRepository.save(application);

        return toDto(saved);
    }

    public List<OfferDto> getOffersForJobSeeker(Long jobSeekerId) {
        Actor.current().requireRole("JOB_SEEKER");
        Actor.current().requireOwner(jobSeekerId);
        return offerRepository.findInvitesByJobSeekerId(jobSeekerId).stream().map(this::toDto).toList();
    }

    public OfferDto getById(Long id) {
        Offer o = offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer with id=" + id + " not found"));
        if ("JOB_SEEKER".equals(Actor.current().role())) Actor.current().requireOwner(o.getApplication().getJobSeekerId());
        else Actor.current().requireOwner(postings.vacancy(o.getApplication().getVacancyId()).employerId());
        return toDto(o);
    }

    @Transactional
    public OfferResponseDto respond(Long offerId, OfferResponseDto dto) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer with id=" + offerId + " not found"));

        Actor.current().requireRole("JOB_SEEKER");
        Actor.current().requireOwner(offer.getApplication().getJobSeekerId());
        if (offer.getOfferResponse() != null) throw new ConflictException("Offer already has a response");
        if (dto.getType() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Response type is required");
        offer.setIsRead(true);
        offerRepository.save(offer);

        OfferResponse response = new OfferResponse();
        response.setMessage(dto.getMessage());
        response.setType(dto.getType());
        response.setCreatedAt(LocalDateTime.now());
        response.setOffer(offer);

        return toResponseDto(offerResponseRepository.save(response));
    }

    private OfferDto toDto(Offer o) {
        return OfferDto.builder()
                .id(o.getId())
                .message(o.getMessage())
                .type(o.getType())
                .isRead(o.getIsRead())
                .createdAt(o.getCreatedAt())
                .applicationId(o.getApplication().getId())
                .build();
    }

    private OfferResponseDto toResponseDto(OfferResponse r) {
        return OfferResponseDto.builder()
                .id(r.getId())
                .message(r.getMessage())
                .type(r.getType())
                .createdAt(r.getCreatedAt())
                .offerId(r.getOffer().getId())
                .build();
    }
}
