package com.example.demo.controllers.candidat;

import com.example.demo.models.Candidat.Diplome;
import com.example.demo.models.Candidat.Candidat;
import com.example.demo.repositories.candidat.DiplomeRepository;
import com.example.demo.repositories.candidat.CandidatRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidats")
public class DiplomeController {
    private final DiplomeRepository diplomeRepository;
    private final CandidatRepository candidatRepository;

    public DiplomeController(DiplomeRepository diplomeRepository, CandidatRepository candidatRepository) {
        this.diplomeRepository = diplomeRepository;
        this.candidatRepository = candidatRepository;
    }

    public static class DiplomeRequest {
        public String intitule;
        public String type;
        public String dateCommission; // yyyy-MM-dd
        public String mention;
        public String pays;
        public String etablissement;
        public String specialite;
        public String ville;
        public String province;
        public Double moyenGenerale;
    }

    @PostMapping("/{candidatId}/diplomes")
    public ResponseEntity<?> addDiplome(@PathVariable Long candidatId, @RequestBody DiplomeRequest req) {
        Optional<Candidat> cOpt = candidatRepository.findById(candidatId);
        if (cOpt.isEmpty()) return ResponseEntity.notFound().build();

        Diplome d = new Diplome();
        d.setCandidat(cOpt.get());
        d.setIntitule(req.intitule);
        d.setType(req.type);
        if (req.dateCommission != null) d.setDateCommission(LocalDate.parse(req.dateCommission));
        d.setMention(req.mention);
        d.setPays(req.pays);
        d.setEtablissement(req.etablissement);
        d.setSpecialite(req.specialite);
        d.setVille(req.ville);
        d.setProvince(req.province);
        d.setMoyenGenerale(req.moyenGenerale);

        Diplome saved = diplomeRepository.save(d);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{candidatId}/diplomes")
    public ResponseEntity<List<Diplome>> listDiplomes(@PathVariable Long candidatId) {
        return ResponseEntity.ok(diplomeRepository.findByCandidat_Id(candidatId));
    }
}
