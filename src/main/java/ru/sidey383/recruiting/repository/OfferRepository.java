package ru.sidey383.recruiting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.sidey383.recruiting.entity.Offer;

import java.util.List;
import java.util.Optional;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    Optional<Offer> findByApplicationId(Long applicationId);

    @Query("SELECT o FROM Offer o WHERE o.application.jobSeeker.id = :jobSeekerId AND o.type = ru.sidey383.recruiting.enums.OfferType.INVITE")
    List<Offer> findInvitesByJobSeekerId(@Param("jobSeekerId") Long jobSeekerId);
}
