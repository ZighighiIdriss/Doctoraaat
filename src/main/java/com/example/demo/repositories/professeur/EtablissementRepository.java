package com.example.demo.repositories.professeur;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.professeur.Etablissement;

public interface EtablissementRepository extends JpaRepository<Etablissement, Long> {
}
