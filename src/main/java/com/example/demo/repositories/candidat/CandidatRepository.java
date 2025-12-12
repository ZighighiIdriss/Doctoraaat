package com.example.demo.repositories.candidat;

import com.example.demo.models.Candidat.Candidat;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidatRepository extends JpaRepository<Candidat, Long> {
    Optional<Candidat> findByUser_Id(Integer userId);
}
