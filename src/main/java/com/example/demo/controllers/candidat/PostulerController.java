package com.example.demo.controllers.candidat;

import com.example.demo.models.Candidat.Postuler;
import com.example.demo.models.Candidat.Candidat;
import com.example.demo.models.professeur.Sujet;
import com.example.demo.repositories.candidat.PostulerRepository;
import com.example.demo.repositories.candidat.CandidatRepository;
import com.example.demo.repositories.professeur.SujetRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidats")
public class PostulerController {
    private final PostulerRepository postulerRepository;
    private final CandidatRepository candidatRepository;
    private final SujetRepository sujetRepository;

    public PostulerController(PostulerRepository postulerRepository, CandidatRepository candidatRepository, SujetRepository sujetRepository) {
        this.postulerRepository = postulerRepository;
        this.candidatRepository = candidatRepository;
        this.sujetRepository = sujetRepository;
    }

    public static class PostulerRequest {
        public Long sujetId;
        public String pathFile;
    }

    @PostMapping("/{candidatId}/postuler")
    public ResponseEntity<?> postuler(@PathVariable Long candidatId, @RequestBody PostulerRequest req) {
        Optional<Candidat> cOpt = candidatRepository.findById(candidatId);
        if (cOpt.isEmpty()) return ResponseEntity.notFound().build();
        Optional<Sujet> sOpt = sujetRepository.findById(req.sujetId);
        if (sOpt.isEmpty()) return ResponseEntity.badRequest().body("sujet not found");

        int count = postulerRepository.countByCandidat_Id(candidatId);
        if (count >= 3) return ResponseEntity.badRequest().body("maximum 3 sujets autorisés");

        // prevent duplicate application to same sujet
        List<Postuler> existing = postulerRepository.findByCandidat_Id(candidatId);
        for (Postuler p : existing) {
            if (p.getSujet() != null && p.getSujet().getId().equals(req.sujetId)) {
                return ResponseEntity.badRequest().body("déjà postulé pour ce sujet");
            }
        }

        Postuler p = new Postuler();
        p.setCandidat(cOpt.get());
        p.setSujet(sOpt.get());
        p.setPathFile(req.pathFile);

        Postuler saved = postulerRepository.save(p);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{candidatId}/postuler")
    public ResponseEntity<List<Postuler>> listPostulations(@PathVariable Long candidatId) {
        return ResponseEntity.ok(postulerRepository.findByCandidat_Id(candidatId));
    }
}
