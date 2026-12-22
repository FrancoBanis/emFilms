package com.emfilms.backend.entities;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "couples")
public class Couple {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, updatable = false)
    private Instant since;
    public Couple() {
        this.since = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Instant getSince() {
        return since;
    }

}
