package ru.sidey383.recruiting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.recruiting.entity.OfferResponse;

import java.util.Optional;

public interface OfferResponseRepository extends JpaRepository<OfferResponse, Long> {

    Optional<OfferResponse> findByOfferId(Long offerId);
}
