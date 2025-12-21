package com.example.demo.repositories.professeur;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.professeur.Sujet;
import java.util.List;

public interface SujetRepository extends JpaRepository<Sujet, Long> {
	java.util.List<Sujet> findByProfesseur_Id(Long professeurId);
	// Méthodes pour DirecteurLabController
	List<Sujet> findByProfesseur_Laboratoire_Id(Long laboratoireId);
	List<Sujet> findByCoDirecteur_Laboratoire_Id(Long laboratoireId);
}
