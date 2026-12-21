package com.emfilms.backend.entities;


import jakarta.persistence.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "invitations")
public class Invitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvitationStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private Cinephile sender;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receiver_id", nullable = false)
    private Cinephile receiver;

    @Column(nullable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant expiresAt;

    public Invitation() {
    }

    public Invitation(Cinephile sender, Cinephile receiver) {
        this.status = InvitationStatus.PENDING;
        this.sender = sender;
        this.receiver = receiver;
        this.createdAt = Instant.now();
        this.expiresAt = createdAt.plus(7, ChronoUnit.DAYS);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public InvitationStatus getStatus() {
        return status;
    }

    public void setStatus(InvitationStatus status) {
        this.status = status;
    }

    public Cinephile getSender() {
        return sender;
    }

    public void setSender(Cinephile sender) {
        this.sender = sender;
    }

    public Cinephile getReceiver() {
        return receiver;
    }

    public void setReceiver(Cinephile receiver) {
        this.receiver = receiver;
    }

    public Instant getCreatedAt() { return createdAt;}

    public void setCreatedAt(Instant createdAt) {this.createdAt = createdAt;}

    public Instant getExpiresAt() {return expiresAt;}

    public void setExpiresAt(Instant expiresAt) {this.expiresAt = expiresAt;}

    public boolean isExpired() { return Instant.now().isAfter(expiresAt); }
}
