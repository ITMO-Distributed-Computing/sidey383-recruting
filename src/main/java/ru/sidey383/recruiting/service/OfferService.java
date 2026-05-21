package ru.sidey383.recruiting.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sidey383.recruiting.dto.OfferDto;
import ru.sidey383.recruiting.dto.OfferResponseDto;
import ru.sidey383.recruiting.entity.Application;
import ru.sidey383.recruiting.entity.Offer;
import ru.sidey383.recruiting.entity.OfferResponse;
import ru.sidey383.recruiting.enums.ApplicationStatus;
import ru.sidey383.recruiting.exception.ConflictException;
import ru.sidey383.recruiting.exception.ResourceNotFoundException;
import ru.sidey383.recruiting.repository.ApplicationRepository;
import ru.sidey383.recruiting.repository.OfferRepository;
import ru.sidey383.recruiting.repository.OfferResponseRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OfferService {

    private final OfferRepository offerRepository;
    private final OfferResponseRepository offerResponseRepository;
    private final ApplicationRepository applicationRepository;

    public OfferDto sendOffer(Long applicationId, OfferDto dto, Long employerId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Отклик с id=" + applicationId + " не найден"));

        offerRepository.findByApplicationId(applicationId).ifPresent(existing -> {
            throw new ConflictException("Резюме уже имеет ответ");
        });

        Offer offer = new Offer();
        offer.setMessage(dto.getMessage());
        offer.setType(dto.getType());
        offer.setIsRead(false);
        offer.setCreatedAt(LocalDateTime.now());
        offer.setApplication(application);

        Offer savedOffer = offerRepository.save(offer);

        application.setStatus(ApplicationStatus.RESPONDED);
        applicationRepository.save(application);

        return toDto(savedOffer);
    }

    public List<OfferDto> getOffersForJobSeeker(Long jobSeekerId) {
        return offerRepository.findInvitesByJobSeekerId(jobSeekerId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public OfferResponseDto respond(Long offerId, OfferResponseDto dto, Long jobSeekerId) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Оффер с id=" + offerId + " не найден"));

        offer.setIsRead(true);
        offerRepository.save(offer);

        OfferResponse response = new OfferResponse();
        response.setMessage(dto.getMessage());
        response.setType(dto.getType());
        response.setCreatedAt(LocalDateTime.now());
        response.setOffer(offer);

        return toResponseDto(offerResponseRepository.save(response));
    }

    private OfferDto toDto(Offer offer) {
        return OfferDto.builder()
                .id(offer.getId())
                .message(offer.getMessage())
                .type(offer.getType())
                .isRead(offer.getIsRead())
                .createdAt(offer.getCreatedAt())
                .applicationId(offer.getApplication().getId())
                .build();
    }

    private OfferResponseDto toResponseDto(OfferResponse response) {
        return OfferResponseDto.builder()
                .id(response.getId())
                .message(response.getMessage())
                .type(response.getType())
                .createdAt(response.getCreatedAt())
                .offerId(response.getOffer().getId())
                .build();
    }
}
