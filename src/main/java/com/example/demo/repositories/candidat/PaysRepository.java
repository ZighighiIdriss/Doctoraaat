package com.example.demo.repositories.candidat;

import com.example.demo.models.Candidat.Pays;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaysRepository extends JpaRepository<Pays, Long> {
}
