package com.example.demo.repositories.professeur;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.professeur.Sujet;

public interface SujetRepository extends JpaRepository<Sujet, Long> {
	java.util.List<Sujet> findByProfesseur_Id(Long professeurId);
}
