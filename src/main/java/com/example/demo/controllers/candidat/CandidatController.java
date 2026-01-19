package com.example.demo.controllers.candidat;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.models.Candidat.Candidat;
import com.example.demo.models.Candidat.Pays;
import com.example.demo.models.auth.AuthUser;
import com.example.demo.repositories.auth.AuthUserRepository;
import com.example.demo.repositories.candidat.CandidatRepository;
import com.example.demo.repositories.candidat.PaysRepository;

@RestController
@RequestMapping("/api/candidats")
public class CandidatController {

    private final AuthUserRepository authUserRepository;
    private final CandidatRepository candidatRepository;
    private final PaysRepository paysRepository;

    public CandidatController(AuthUserRepository authUserRepository, CandidatRepository candidatRepository, PaysRepository paysRepository) {
        this.authUserRepository = authUserRepository;
        this.candidatRepository = candidatRepository;
        this.paysRepository = paysRepository;
    }
    public static class ProfileRequest {
        public String cne;
        public String cin;
        public String nomCandidatAr;
        public String prenomCandidatAr;
        public String adresse;
        public String adresseAr;
        public String sexe;
        public String villeDeNaissance;
        public String villeDeNaissanceAr;
        public String ville;
        public String dateDeNaissance; // in ISO format: yyyy-MM-dd
        public String typeDeHandiCape;
        public String academie;
        public String telCandidat;
        public String pathCv;
        public String pathPhoto;
        public Integer etatDossier;
        public String situationFamiliale;
        public Boolean fonctionaire;
        public Long paysId;
    }

    @PostMapping("/{userId}/profile")
    public ResponseEntity<?> completeProfile(@PathVariable Integer userId, @RequestBody ProfileRequest req) {
        Optional<AuthUser> uOpt = authUserRepository.findById(userId);
        if (uOpt.isEmpty()) return ResponseEntity.notFound().build();
        if (req.paysId == null) return ResponseEntity.badRequest().body("paysId required");

        Optional<Pays> pOpt = paysRepository.findById(req.paysId);
        if (pOpt.isEmpty()) return ResponseEntity.badRequest().body("pays not found");

        Candidat c = new Candidat();
        c.setUser(uOpt.get());
        c.setPays(pOpt.get());
        c.setCne(req.cne);
        c.setCin(req.cin);
        c.setNomCandidatAr(req.nomCandidatAr);
        c.setPrenomCandidatAr(req.prenomCandidatAr);
        c.setAdresse(req.adresse);
        c.setAdresseAr(req.adresseAr);
        c.setSexe(req.sexe);
        c.setVilleDeNaissance(req.villeDeNaissance);
        c.setVilleDeNaissanceAr(req.villeDeNaissanceAr);
        c.setVille(req.ville);
        if (req.dateDeNaissance != null) c.setDateDeNaissance(LocalDate.parse(req.dateDeNaissance));
        c.setTypeDeHandiCape(req.typeDeHandiCape);
        c.setAcademie(req.academie);
        c.setTelCandidat(req.telCandidat);
        c.setPathCv(req.pathCv);
        c.setPathPhoto(req.pathPhoto);
        c.setEtatDossier(req.etatDossier);
        c.setSituationFamiliale(req.situationFamiliale);
        c.setFonctionaire(req.fonctionaire);

        Candidat saved = candidatRepository.save(c);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<?> getByUser(@PathVariable Integer userId) {
        return candidatRepository.findByUser_Id(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}