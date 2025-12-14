package com.example.demo.repositories.professeur;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.professeur.FormationDoctorale;

public interface FormationDoctoraleRepository extends JpaRepository<FormationDoctorale, Long> {
}
