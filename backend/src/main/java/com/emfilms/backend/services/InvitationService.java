package com.emfilms.backend.services;


import com.emfilms.backend.dto.InvitationResponseDTO;
import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.entities.Invitation;
import com.emfilms.backend.entities.InvitationStatus;
import com.emfilms.backend.exceptions.InvalidInvitationException;
import com.emfilms.backend.repository.CinephileRepository;
import com.emfilms.backend.repository.InvitationRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class InvitationService {
    private final InvitationRepository invitationRepository;
    private final CinephileRepository cinephileRepository;

    public InvitationService(InvitationRepository invitationRepository, CinephileRepository cinephileRepository) {
        this.invitationRepository = invitationRepository;
        this.cinephileRepository = cinephileRepository;
    }

    @Transactional
    public void send (Cinephile sender, String receiverEmail) {
        Optional<Cinephile> found = cinephileRepository.findByEmail(receiverEmail);
        if (found.isEmpty()) { return; }
        Cinephile receiver = found.get();
        if (sender.getIdUser().equals(receiver.getIdUser())) throw
            new InvalidInvitationException("You can't invite yourself.");
        if (sender.getCouple() != null || receiver.getCouple() != null) throw
            new InvalidInvitationException("Invitation not allowed.");
        if (invitationRepository.existsBySenderAndReceiverAndStatusAndExpiresAtAfter(
                sender,receiver, InvitationStatus.PENDING, Instant.now()))
            throw new InvalidInvitationException("Invitation already sent.");
        if (invitationRepository.countBySenderAndReceiverAndStatus(
                sender,receiver,InvitationStatus.REJECTED) >= 3)
            throw new InvalidInvitationException("Invitation not allowed.");
        invitationRepository.save(new Invitation(sender,receiver));
    }
    @Transactional (readOnly = true)
    public List<InvitationResponseDTO> getReceived(Long receiverId) {
        Cinephile receiver = cinephileRepository.findById(receiverId).orElseThrow();
        return invitationRepository
                .findActiveReceived(receiver,InvitationStatus.PENDING, Instant.now())
                .stream()
                .map(i -> new InvitationResponseDTO(
                        i.getId(),
                        i.getSender().getNickName(),
                        i.getCreatedAt(),
                        i.getExpiresAt()
                )).toList();
    }

}
