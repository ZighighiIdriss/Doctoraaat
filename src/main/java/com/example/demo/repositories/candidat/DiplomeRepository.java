package com.example.demo.repositories.candidat;

import com.example.demo.models.Candidat.Diplome;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiplomeRepository extends JpaRepository<Diplome, Long> {
    List<Diplome> findByCandidat_Id(Long candidatId);
}
