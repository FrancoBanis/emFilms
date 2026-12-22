package com.emfilms.backend.repository;

import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.entities.Invitation;
import com.emfilms.backend.entities.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {

    long countBySenderAndReceiverAndStatus(Cinephile sender, Cinephile receiver, InvitationStatus status);

    boolean existsBySenderAndReceiverAndStatus(Cinephile sender, Cinephile receiver, InvitationStatus status);

    boolean existsBySenderAndReceiverAndStatusAndExpiresAtAfter(Cinephile sender, Cinephile receiver, InvitationStatus status, Instant now);

    List<Invitation> findByReceiverAndStatusOrderByCreatedAtDesc(Cinephile receiver, InvitationStatus status);

    List<Invitation> findBySenderAndStatus(Cinephile sender, InvitationStatus status);

    @Query("""

            SELECT i FROM Invitation i JOIN FETCH i.sender
            WHERE i.receiver = :receiver AND i.status = :status AND i.expiresAt > :now
                ORDER BY i.createdAt DESC """)
    List<Invitation> findActiveReceived(@Param("receiver") Cinephile receiver,
                                        @Param("status") InvitationStatus status,
                                        @Param("now") Instant now);



    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Invitation i SET i.status = :to 
        WHERE i.status = :from AND (i.sender IN :users OR i.receiver IN :users)""")
    int cancelPendingOf(@Param("users") List<Cinephile> users, @Param("from") InvitationStatus from, @Param("to") InvitationStatus to);


}
