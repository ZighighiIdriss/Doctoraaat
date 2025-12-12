package com.example.demo.repositories.candidat;

import com.example.demo.models.Candidat.Annexe;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnexeRepository extends JpaRepository<Annexe, Long> {
    List<Annexe> findByDiplome_Id(Long diplomeId);
}
