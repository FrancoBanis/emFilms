package com.emfilms.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import com.emfilms.backend.entities.Cinephile;
import com.emfilms.backend.entities.Couple;

@Repository
public interface CinephileRepository extends JpaRepository<Cinephile, Long> {
  Optional<Cinephile> findByEmail(String email);

  boolean existsByEmail(String email);

  Optional<Cinephile> findByCoupleAndIdUserNot(Couple couple, Long idUser);
}
