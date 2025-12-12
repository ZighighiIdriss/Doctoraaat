package com.example.demo.controllers.directeur;

import com.example.demo.models.Candidat.Candidat;
import com.example.demo.models.Candidat.Postuler;
import com.example.demo.models.professeur.Laboratoire;
import com.example.demo.models.professeur.Professeur;
import com.example.demo.repositories.candidat.PostulerRepository;
import com.example.demo.repositories.candidat.CandidatRepository;
import com.example.demo.repositories.professeur.LaboratoireRepository;
import com.example.demo.repositories.professeur.ProfesseurRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/directeur")
public class DirecteurController {

    private final LaboratoireRepository laboratoireRepository;
    private final ProfesseurRepository professeurRepository;
    private final PostulerRepository postulerRepository;
    private final CandidatRepository candidatRepository;

    public DirecteurController(LaboratoireRepository laboratoireRepository, ProfesseurRepository professeurRepository, PostulerRepository postulerRepository, CandidatRepository candidatRepository) {
        this.laboratoireRepository = laboratoireRepository;
        this.professeurRepository = professeurRepository;
        this.postulerRepository = postulerRepository;
        this.candidatRepository = candidatRepository;
    }

    public static class ChangeDirectorRequest {
        public Long professeurId;
    }

    // Changer le directeur d'un laboratoire
    @PutMapping("/laboratoires/{laboId}/directeur")
    public ResponseEntity<?> changeDirector(@PathVariable Long laboId, @RequestBody ChangeDirectorRequest req) {
        Optional<Laboratoire> lOpt = laboratoireRepository.findById(laboId);
        if (lOpt.isEmpty()) return ResponseEntity.notFound().build();
        if (req == null || req.professeurId == null) return ResponseEntity.badRequest().body("professeurId required");

        Optional<Professeur> pOpt = professeurRepository.findById(req.professeurId);
        if (pOpt.isEmpty()) return ResponseEntity.badRequest().body("professeur not found");

        Laboratoire labo = lOpt.get();
        labo.setDirecteur(pOpt.get());
        laboratoireRepository.save(labo);
        return ResponseEntity.ok(labo);
    }

    // Lister les candidats relevant du directeur (par laboratoire)
    @GetMapping("/{directeurId}/candidats")
    public ResponseEntity<?> listCandidatsByDirecteur(@PathVariable Long directeurId) {
        Optional<Laboratoire> lOpt = laboratoireRepository.findByDirecteur_Id(directeurId);
        if (lOpt.isEmpty()) return ResponseEntity.notFound().build();
        Long laboId = lOpt.get().getId();

        // collect postulations liées aux sujets dont le professeur ou coDirecteur appartient au labo
        List<Postuler> fromProf = postulerRepository.findBySujet_Professeur_Laboratoire_Id(laboId);
        List<Postuler> fromCo = postulerRepository.findBySujet_CoDirecteur_Laboratoire_Id(laboId);

        Set<Long> candidatIds = new HashSet<>();
        List<Candidat> candidats = new ArrayList<>();

        for (Postuler p : fromProf) {
            if (p.getCandidat() != null && p.getCandidat().getId() != null && !candidatIds.contains(p.getCandidat().getId())) {
                candidatIds.add(p.getCandidat().getId());
                candidats.add(p.getCandidat());
            }
        }
        for (Postuler p : fromCo) {
            if (p.getCandidat() != null && p.getCandidat().getId() != null && !candidatIds.contains(p.getCandidat().getId())) {
                candidatIds.add(p.getCandidat().getId());
                candidats.add(p.getCandidat());
            }
        }

        return ResponseEntity.ok(candidats);
    }
}
