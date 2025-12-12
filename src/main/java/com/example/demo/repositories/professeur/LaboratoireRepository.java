package com.example.demo.repositories.professeur;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.professeur.Laboratoire;

public interface LaboratoireRepository extends JpaRepository<Laboratoire, Long> {
    Optional<Laboratoire> findByDirecteur_Id(Long directeurId);
}
