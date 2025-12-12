package com.example.demo.repositories.professeur;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.professeur.Professeur;

public interface ProfesseurRepository extends JpaRepository<Professeur, Long> {
    List<Professeur> findByLaboratoire_Id(Long laboId);
}
