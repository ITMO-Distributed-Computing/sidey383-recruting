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

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OfferService {

    private final OfferRepository offerRepository;
    private final OfferResponseRepository offerResponseRepository;
    private final ApplicationRepository applicationRepository;

    public OfferDto sendOffer(Long applicationId, OfferDto dto) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application with id=" + applicationId + " not found"));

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
        return offerRepository.findInvitesByJobSeekerId(jobSeekerId).stream().map(this::toDto).toList();
    }

    public OfferDto getById(Long id) {
        Offer o = offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer with id=" + id + " not found"));
        return toDto(o);
    }

    public OfferResponseDto respond(Long offerId, OfferResponseDto dto) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer with id=" + offerId + " not found"));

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
