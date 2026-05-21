package ru.sidey383.application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sidey383.application.entity.OfferResponse;

public interface OfferResponseRepository extends JpaRepository<OfferResponse, Long> {
}
