package com.example.demo.controllers.professeur;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.models.Candidat.Candidat;
import com.example.demo.models.Candidat.Postuler;
import com.example.demo.models.auth.AuthUser;
import com.example.demo.models.professeur.Commission;
import com.example.demo.models.professeur.FormationDoctorale;
import com.example.demo.models.professeur.Laboratoire;
import com.example.demo.models.professeur.Professeur;
import com.example.demo.models.professeur.Sujet;
import com.example.demo.repositories.auth.AuthUserRepository;
import com.example.demo.repositories.candidat.CandidatRepository;
import com.example.demo.repositories.candidat.PostulerRepository;
import com.example.demo.repositories.professeur.CommissionRepository;
import com.example.demo.repositories.professeur.EtablissementRepository;
import com.example.demo.repositories.professeur.FormationDoctoraleRepository;
import com.example.demo.repositories.professeur.LaboratoireRepository;
import com.example.demo.repositories.professeur.ProfesseurRepository;
import com.example.demo.repositories.professeur.SujetRepository;

@RestController
@RequestMapping("/api/professeurs")
public class ProfesseurController {

    private final AuthUserRepository authUserRepository;
    private final ProfesseurRepository professeurRepository;
    private final SujetRepository sujetRepository;
    private final PostulerRepository postulerRepository;
    private final CommissionRepository commissionRepository;
    private final LaboratoireRepository laboratoireRepository;
    private final EtablissementRepository etablissementRepository;
    private final FormationDoctoraleRepository formationDoctoraleRepository;
    private final CandidatRepository candidatRepository;

    public ProfesseurController(AuthUserRepository authUserRepository, ProfesseurRepository professeurRepository, SujetRepository sujetRepository, PostulerRepository postulerRepository, CommissionRepository commissionRepository, LaboratoireRepository laboratoireRepository, EtablissementRepository etablissementRepository, FormationDoctoraleRepository formationDoctoraleRepository, CandidatRepository candidatRepository) {
        this.authUserRepository = authUserRepository;
        this.professeurRepository = professeurRepository;
        this.sujetRepository = sujetRepository;
        this.postulerRepository = postulerRepository;
        this.commissionRepository = commissionRepository;
        this.laboratoireRepository = laboratoireRepository;
        this.etablissementRepository = etablissementRepository;
        this.formationDoctoraleRepository = formationDoctoraleRepository;
        this.candidatRepository = candidatRepository;
    }

    public static class ProfileRequest {
        public String cin;
        public String telProfesseur;
        public String pathPhoto;
        public String grade;
        public String numSOM;
        public Integer nombreEncadrer;
        public Integer nombreProposer;
        public String etablissementId;
        public Long laboratoireId;
        public Integer userId;
    }

    @PostMapping("/{userId}/profile")
    public ResponseEntity<?> completeProfile(@PathVariable Integer userId, @RequestBody ProfileRequest req) {
        try {
            Optional<AuthUser> uOpt = authUserRepository.findById(userId);
            if (uOpt.isEmpty()) return ResponseEntity.notFound().build();

            Professeur p = new Professeur();
            p.setUser(uOpt.get());
            p.setCin(req.cin);
            p.setTelProfesseur(req.telProfesseur);
            p.setPathPhoto(req.pathPhoto);
            p.setGrade(req.grade);
            p.setNumSOM(req.numSOM);
            p.setNombreEncadrer(req.nombreEncadrer);
            p.setNombreProposer(req.nombreProposer);

            // L'établissement est obligatoire (nullable = false)
            if (req.etablissementId == null || req.etablissementId.isEmpty()) {
                return ResponseEntity.badRequest().body("etablissementId est requis");
            }
            
            // Utiliser la méthode personnalisée findByIdEtablissement
            Optional<com.example.demo.models.professeur.Etablissement> eOpt = 
                etablissementRepository.findByIdEtablissement(req.etablissementId);
            if (eOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Établissement avec l'ID '" + req.etablissementId + "' non trouvé");
            }
            p.setEtablissement(eOpt.get());

            // Le laboratoire est optionnel
            if (req.laboratoireId != null) {
                Optional<Laboratoire> lOpt = laboratoireRepository.findById(req.laboratoireId);
                if (lOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body("Laboratoire avec l'ID '" + req.laboratoireId + "' non trouvé");
                }
                lOpt.ifPresent(p::setLaboratoire);
            }

            Professeur saved = professeurRepository.save(p);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erreur: " + e.getMessage());
        }
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<?> getByUser(@PathVariable Integer userId) {
        return professeurRepository.findByUser_Id(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public static class SujetRequest {
        public String titre;
        public String description;
        public Long formationDoctoraleId;
    }

    @PostMapping("/{professeurId}/sujets")
    public ResponseEntity<?> createSujet(@PathVariable Long professeurId, @RequestBody SujetRequest req) {
        Optional<Professeur> pOpt = professeurRepository.findById(professeurId);
        if (pOpt.isEmpty()) return ResponseEntity.notFound().build();
        if (req == null || req.titre == null || req.formationDoctoraleId == null) return ResponseEntity.badRequest().body("titre and formationDoctoraleId required");

        Optional<FormationDoctorale> fOpt = formationDoctoraleRepository.findById(req.formationDoctoraleId);
        if (fOpt.isEmpty()) return ResponseEntity.badRequest().body("formationDoctorale not found");

        Sujet s = new Sujet();
        s.setTitre(req.titre);
        s.setDescription(req.description);
        s.setProfesseur(pOpt.get());
        s.setFormationDoctorale(fOpt.get());

        Sujet saved = sujetRepository.save(s);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{professeurId}/sujets")
    public ResponseEntity<?> listSujets(@PathVariable Long professeurId) {
        List<Sujet> sujets = sujetRepository.findByProfesseur_Id(professeurId);
        return ResponseEntity.ok(sujets);
    }

    @GetMapping("/{professeurId}/candidats")
    public ResponseEntity<?> listCandidats(@PathVariable Long professeurId) {
        List<Postuler> posts = postulerRepository.findBySujet_Professeur_Id(professeurId);
        Set<Long> ids = new HashSet<>();
        List<Candidat> candidats = new ArrayList<>();
        for (Postuler p : posts) {
            if (p.getCandidat() != null && p.getCandidat().getId() != null && !ids.contains(p.getCandidat().getId())) {
                ids.add(p.getCandidat().getId());
                candidats.add(p.getCandidat());
            }
        }
        return ResponseEntity.ok(candidats);
    }

    @GetMapping("/{professeurId}/candidats/{candidatId}")
    public ResponseEntity<?> getCandidatIfApplied(@PathVariable Long professeurId, @PathVariable Long candidatId) {
        List<Postuler> posts = postulerRepository.findBySujet_Professeur_Id(professeurId);
        for (Postuler p : posts) {
            if (p.getCandidat() != null && p.getCandidat().getId() != null && p.getCandidat().getId().equals(candidatId)) {
                return ResponseEntity.ok(p.getCandidat());
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{professeurId}/inscription")
    public ResponseEntity<?> inscription(@PathVariable Long professeurId, @RequestBody ProfileRequest req) {
        // For simplicity, inscription here updates an existing Professeur record or creates one for given userId
        if (req == null || req.userId == null) return ResponseEntity.badRequest().body("userId required");
        Optional<AuthUser> uOpt = authUserRepository.findById(req.userId);
        if (uOpt.isEmpty()) return ResponseEntity.badRequest().body("user not found");

        Professeur p = new Professeur();
        p.setUser(uOpt.get());
        p.setCin(req.cin);
        p.setTelProfesseur(req.telProfesseur);
        if (req.etablissementId != null) {
            etablissementRepository.findByIdEtablissement(req.etablissementId).ifPresent(p::setEtablissement);
        }
        if (req.laboratoireId != null) {
            laboratoireRepository.findById(req.laboratoireId).ifPresent(p::setLaboratoire);
        }

        Professeur saved = professeurRepository.save(p);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{professeurId}/commissions")
    public ResponseEntity<?> listCommissions(@PathVariable Long professeurId) {
        Optional<Professeur> pOpt = professeurRepository.findById(professeurId);
        if (pOpt.isEmpty()) return ResponseEntity.notFound().build();
        if (pOpt.get().getLaboratoire() == null) return ResponseEntity.ok(List.of());
        Long laboId = pOpt.get().getLaboratoire().getId();
        List<Commission> commissions = commissionRepository.findByLaboratoire_Id(laboId);
        return ResponseEntity.ok(commissions);
    }

    @GetMapping("/{professeurId}/sujets/{sujetId}/pv")
    public ResponseEntity<?> downloadPv(@PathVariable Long professeurId, @PathVariable Long sujetId) {
        Optional<Sujet> sOpt = sujetRepository.findById(sujetId);
        if (sOpt.isEmpty()) return ResponseEntity.notFound().build();
        Sujet s = sOpt.get();
        if (s.getProfesseur() == null || !s.getProfesseur().getId().equals(professeurId)) return ResponseEntity.status(403).body("forbidden");

        List<Postuler> posts = postulerRepository.findBySujet_Id(sujetId);

        StringBuilder sb = new StringBuilder();
        sb.append("postulerId,candidatId,nom,prenom,email\n");
        for (Postuler p : posts) {
            Candidat c = p.getCandidat();
            String email = "";
            if (c != null && c.getUser() != null) email = c.getUser().getEmail();
            sb.append(p.getId()).append(",");
            sb.append(c != null && c.getId() != null ? c.getId() : "").append(",");
            sb.append(c != null && c.getNomCandidatAr() != null ? c.getNomCandidatAr() : "").append(",");
            sb.append(c != null && c.getPrenomCandidatAr() != null ? c.getPrenomCandidatAr() : "").append(",");
            sb.append(email).append("\n");
        }

        byte[] data = sb.toString().getBytes(StandardCharsets.UTF_8);
        ByteArrayResource resource = new ByteArrayResource(data);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv; charset=UTF-8"));
        ContentDisposition cd = ContentDisposition.attachment().filename("pv_sujet_" + sujetId + ".csv").build();
        headers.setContentDisposition(cd);

        return ResponseEntity.ok().headers(headers).body(resource);
    }
}
