package com.example.demo.repositories.professeur;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.models.professeur.Etablissement;
import com.example.demo.models.professeur.EtablissementId;
import java.util.Optional;

public interface EtablissementRepository extends JpaRepository<Etablissement, EtablissementId> {
    Optional<Etablissement> findByIdEtablissement(String idEtablissement);
}
