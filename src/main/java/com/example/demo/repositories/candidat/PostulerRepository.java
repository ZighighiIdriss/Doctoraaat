package com.example.demo.repositories.candidat;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.Candidat.Postuler;

public interface PostulerRepository extends JpaRepository<Postuler, Long> {
    List<Postuler> findByCandidat_Id(Long candidatId);
    int countByCandidat_Id(Long candidatId);
    List<Postuler> findBySujet_Professeur_Laboratoire_Id(Long laboId);
    List<Postuler> findBySujet_CoDirecteur_Laboratoire_Id(Long laboId);
    java.util.List<Postuler> findBySujet_Professeur_Id(Long professeurId);
    java.util.List<Postuler> findBySujet_Id(Long sujetId);
}
