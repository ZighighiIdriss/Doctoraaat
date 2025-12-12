package com.example.demo.repositories.professeur;

import com.example.demo.models.professeur.Sujet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SujetRepository extends JpaRepository<Sujet, Long> {
}
