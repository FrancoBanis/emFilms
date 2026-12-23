package com.emfilms.backend.services;


import com.emfilms.backend.dto.InvitationResponseDTO;
import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.entities.Couple;
import com.emfilms.backend.entities.Invitation;
import com.emfilms.backend.entities.InvitationStatus;
import com.emfilms.backend.exceptions.InvalidInvitationExceptionHandler;
import com.emfilms.backend.exceptions.InvitationNotFoundExceptionHandler;
import com.emfilms.backend.repository.CinephileRepository;
import com.emfilms.backend.repository.CoupleRepository;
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
    private final CoupleRepository coupleRepository;

    public InvitationService(InvitationRepository invitationRepository, CinephileRepository cinephileRepository, CoupleRepository coupleRepository) {
        this.invitationRepository = invitationRepository;
        this.cinephileRepository = cinephileRepository;
        this.coupleRepository = coupleRepository;
    }

    @Transactional
    public void send (Cinephile sender, String receiverEmail) {
        Optional<Cinephile> found = cinephileRepository.findByEmail(receiverEmail);
        if (found.isEmpty()) { return; }
        Cinephile receiver = found.get();
        if (sender.getIdUser().equals(receiver.getIdUser())) throw
            new InvalidInvitationExceptionHandler("You can't invite yourself.");
        if (sender.getCouple() != null || receiver.getCouple() != null) throw
            new InvalidInvitationExceptionHandler("Invitation not allowed.");
        if (invitationRepository.existsBySenderAndReceiverAndStatusAndExpiresAtAfter(
                sender,receiver, InvitationStatus.PENDING, Instant.now()))
            throw new InvalidInvitationExceptionHandler("Invitation already sent.");
        if (invitationRepository.countBySenderAndReceiverAndStatus(
                sender,receiver,InvitationStatus.REJECTED) >= 3)
            throw new InvalidInvitationExceptionHandler("Invitation not allowed.");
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
    @Transactional
    public void reject ( Long receiverId, Long invitationId  ) {
        Invitation  inv = findOwnedPending(receiverId, invitationId);
        inv.setStatus(InvitationStatus.REJECTED);
    }
    private Invitation findOwnedPending (Long receiverId , Long id) {
        Invitation inv = invitationRepository.findById(id)
                .filter(i -> i.getReceiver().getIdUser().equals(receiverId))
                .orElseThrow(() -> new InvitationNotFoundExceptionHandler("Invitation not found."));
        if (inv.getStatus() != InvitationStatus.PENDING || inv.isExpired())
            throw new InvitationNotFoundExceptionHandler("Invitation is not longer valid.");
        return inv;
    }
    @Transactional
    public void accept ( Long receiverId , Long invitationId) {
        Invitation inv = findOwnedPending(receiverId,invitationId);

        Cinephile sender = inv.getSender();
        Cinephile receiver = inv.getReceiver();

        if (sender.getCouple() != null || receiver.getCouple() != null) {
            throw new InvalidInvitationExceptionHandler("Invitation is no longer valid.");
        }

        Couple couple = coupleRepository.save(new Couple());

        sender.setCouple(couple);
        receiver.setCouple(couple);
        inv.setStatus(InvitationStatus.ACCEPTED);

        invitationRepository.cancelPendingOf(List.of(sender,receiver), InvitationStatus.PENDING, InvitationStatus.CANCELLED);

    }
}
