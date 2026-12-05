package com.emfilms.backend.repository;

import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.entities.Invitation;
import com.emfilms.backend.entities.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {

    long countBySenderAndReceiverAndStatus (Cinephile sender, Cinephile receiver, InvitationStatus status);
    boolean existsBySenderAndReceiverAndStatus (Cinephile sender, Cinephile receiver, InvitationStatus status);
    boolean existsBySenderAndReceiverAndStatusAndExpiresAtAfter(Cinephile sender, Cinephile receiver, InvitationStatus status, Instant now);
    List<Invitation> findByReceiverAndStatusOrderByCreatedAtDesc (Cinephile receiver, InvitationStatus status);
    List<Invitation> findBySenderAndStatus (Cinephile sender , InvitationStatus status);

}
