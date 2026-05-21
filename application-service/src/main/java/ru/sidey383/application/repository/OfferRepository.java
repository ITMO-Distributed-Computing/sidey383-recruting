package ru.sidey383.application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.sidey383.application.entity.Offer;

import java.util.List;
import java.util.Optional;

public interface OfferRepository extends JpaRepository<Offer, Long> {
    Optional<Offer> findByApplicationId(Long applicationId);

    @Query("SELECT o FROM Offer o WHERE o.application.jobSeekerId = :jobSeekerId AND o.type = ru.sidey383.application.enums.OfferType.INVITE")
    List<Offer> findInvitesByJobSeekerId(Long jobSeekerId);
}
