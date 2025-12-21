package com.example.demo.controllers.directeur;

import com.example.demo.models.Candidat.Candidat;
import com.example.demo.models.Candidat.Postuler;
import com.example.demo.models.professeur.Laboratoire;
import com.example.demo.models.professeur.Professeur;
import com.example.demo.models.professeur.Sujet;
import com.example.demo.repositories.candidat.PostulerRepository;
import com.example.demo.repositories.candidat.CandidatRepository;
import com.example.demo.repositories.professeur.LaboratoireRepository;
import com.example.demo.repositories.professeur.ProfesseurRepository;
import com.example.demo.repositories.professeur.SujetRepository;
import com.example.demo.repositories.professeur.FormationDoctoraleRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/directeur")
public class DirecteurLabController {

    private final LaboratoireRepository laboratoireRepository;
    private final ProfesseurRepository professeurRepository;
    private final PostulerRepository postulerRepository;
    private final CandidatRepository candidatRepository;
    private final SujetRepository sujetRepository;
    private final FormationDoctoraleRepository formationDoctoraleRepository;

    public DirecteurLabController(
            LaboratoireRepository laboratoireRepository,
            ProfesseurRepository professeurRepository,
            PostulerRepository postulerRepository,
            CandidatRepository candidatRepository,
            SujetRepository sujetRepository,
            FormationDoctoraleRepository formationDoctoraleRepository) {
        this.laboratoireRepository = laboratoireRepository;
        this.professeurRepository = professeurRepository;
        this.postulerRepository = postulerRepository;
        this.candidatRepository = candidatRepository;
        this.sujetRepository = sujetRepository;
        this.formationDoctoraleRepository = formationDoctoraleRepository;
    }

    // Utilitaire : récupère l'ID du directeur authentifié (à adapter selon votre modèle User)
    private Long getAuthenticatedProfesseurId(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails)) {
            throw new SecurityException("Utilisateur non authentifié");
        }
        // Supposons que le username soit l'ID du professeur (ou ajustez selon votre implémentation)
        String username = ((UserDetails) auth.getPrincipal()).getUsername();
        try {
            return Long.parseLong(username);
        } catch (NumberFormatException e) {
            throw new SecurityException("ID de professeur invalide dans le token");
        }
    }

    private Laboratoire getLaboratoireByDirecteurId(Long directeurId) {
        return laboratoireRepository.findByDirecteur_Id(directeurId)
                .orElseThrow(() -> new NoSuchElementException("Laboratoire non trouvé pour ce directeur"));
    }

    // --- 1. Changer le directeur d’un laboratoire ---
    public static class ChangeDirectorRequest {
        public Long professeurId;
    }

    @PutMapping("/laboratoires/{laboId}/directeur")
    public ResponseEntity<?> changeDirector(@PathVariable Long laboId, @RequestBody ChangeDirectorRequest req, Authentication auth) {
        // Vérifier que l'utilisateur authentifié est bien le directeur actuel (ou admin)
        Laboratoire labo = laboratoireRepository.findById(laboId)
                .orElseThrow(() -> new NoSuchElementException("Laboratoire non trouvé"));

        Long currentDirectorId = labo.getDirecteur() != null ? labo.getDirecteur().getId() : null;
        Long requesterId = getAuthenticatedProfesseurId(auth);

        // Option : autoriser uniquement si c'est le directeur actuel OU un rôle admin
        if (!Objects.equals(requesterId, currentDirectorId)) {
            return ResponseEntity.status(403).body("Accès refusé : vous n'êtes pas le directeur de ce laboratoire");
        }

        if (req == null || req.professeurId == null) {
            return ResponseEntity.badRequest().body("professeurId requis");
        }

        Professeur nouveauDirecteur = professeurRepository.findById(req.professeurId)
                .orElseThrow(() -> new NoSuchElementException("Professeur non trouvé"));

        labo.setDirecteur(nouveauDirecteur);
        laboratoireRepository.save(labo);
        return ResponseEntity.ok(labo);
    }

    // --- 2. Consulter les candidats (liés aux sujets du laboratoire) ---
    @GetMapping("/candidats")
    public ResponseEntity<?> listCandidatsByDirecteur(Authentication auth) {
        Long directeurId = getAuthenticatedProfesseurId(auth);
        Laboratoire labo = getLaboratoireByDirecteurId(directeurId);
        Long laboId = labo.getId();

        Set<Candidat> candidats = new HashSet<>();
        candidats.addAll(
            postulerRepository.findBySujet_Professeur_Laboratoire_Id(laboId)
                .stream()
                .map(Postuler::getCandidat)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet())
        );
        candidats.addAll(
            postulerRepository.findBySujet_CoDirecteur_Laboratoire_Id(laboId)
                .stream()
                .map(Postuler::getCandidat)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet())
        );

        return ResponseEntity.ok(new ArrayList<>(candidats));
    }

    // --- 3. Consulter les sujets du laboratoire ---
    @GetMapping("/sujets")
    public ResponseEntity<?> listSujets(Authentication auth) {
        Long directeurId = getAuthenticatedProfesseurId(auth);
        Laboratoire labo = getLaboratoireByDirecteurId(directeurId);
        Long laboId = labo.getId();

        List<Sujet> sujetsProf = sujetRepository.findByProfesseur_Laboratoire_Id(laboId);
        List<Sujet> sujetsCoDir = sujetRepository.findByCoDirecteur_Laboratoire_Id(laboId);

        Set<Sujet> tousSujets = new HashSet<>(sujetsProf);
        tousSujets.addAll(sujetsCoDir);

        return ResponseEntity.ok(new ArrayList<>(tousSujets));
    }

    // --- 4. Créer un sujet ---
    public static class SujetRequest {
        public String titre;
        public String description;
        public Long professeurId;
        public Long formationDoctoraleId;
    }

    @PostMapping("/sujets")
    public ResponseEntity<?> createSujet(@RequestBody SujetRequest req, Authentication auth) {
        if (req == null || req.titre == null || req.professeurId == null || req.formationDoctoraleId == null) {
            return ResponseEntity.badRequest().body("titre, professeurId et formationDoctoraleId requis");
        }

        Long directeurId = getAuthenticatedProfesseurId(auth);
        Laboratoire labo = getLaboratoireByDirecteurId(directeurId);

        Professeur prof = professeurRepository.findById(req.professeurId)
                .orElseThrow(() -> new NoSuchElementException("Professeur non trouvé"));

        // Vérifier que le professeur appartient au laboratoire du directeur
        if (!Objects.equals(prof.getLaboratoire().getId(), labo.getId())) {
            return ResponseEntity.status(403).body("Le professeur doit appartenir à votre laboratoire");
        }

        var formation = formationDoctoraleRepository.findById(req.formationDoctoraleId)
                .orElseThrow(() -> new NoSuchElementException("Formation doctorale non trouvée"));

        Sujet sujet = new Sujet();
        sujet.setTitre(req.titre);
        sujet.setDescription(req.description);
        sujet.setProfesseur(prof);
        sujet.setFormationDoctorale(formation);

        return ResponseEntity.ok(sujetRepository.save(sujet));
    }

    // --- 5. Téléverser des sujets via CSV ---
    @PostMapping("/sujets/upload")
    public ResponseEntity<?> uploadSujets(@RequestBody String csv, Authentication auth) {
        if (csv == null || csv.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Contenu CSV requis");
        }

        Long directeurId = getAuthenticatedProfesseurId(auth);
        Laboratoire labo = getLaboratoireByDirecteurId(directeurId);
        Long laboId = labo.getId();

        String[] lines = csv.split("\r?\n");
        List<Sujet> created = new ArrayList<>();
        int lineNo = 0;

        for (String line : lines) {
            lineNo++;
            if (line.trim().isEmpty()) continue;
            String[] cols = line.split(",", -1); // -1 pour conserver les champs vides
            if (cols.length < 4) continue;

            String titre = cols[0].trim();
            String description = cols.length > 1 ? cols[1].trim() : "";
            Long profId = null;
            Long formId = null;

            try {
                profId = Long.parseLong(cols[2].trim());
                formId = Long.parseLong(cols[3].trim());
            } catch (NumberFormatException e) {
                continue; // sauter en-tête ou ligne invalide
            }

            var profOpt = professeurRepository.findById(profId);
            var formOpt = formationDoctoraleRepository.findById(formId);

            if (profOpt.isEmpty() || formOpt.isEmpty()) continue;

            Professeur prof = profOpt.get();
            // Vérifier que le professeur est dans le laboratoire du directeur
            if (prof.getLaboratoire() == null || !prof.getLaboratoire().getId().equals(laboId)) {
                continue; // ignorer si hors labo
            }

            Sujet s = new Sujet();
            s.setTitre(titre);
            s.setDescription(description);
            s.setProfesseur(prof);
            s.setFormationDoctorale(formOpt.get());
            created.add(sujetRepository.save(s));
        }

        return ResponseEntity.ok(created);
    }

    // --- 6. Voir les inscrits (postulations) ---
    @GetMapping("/inscrits")
    public ResponseEntity<?> listInscrits(Authentication auth) {
        Long directeurId = getAuthenticatedProfesseurId(auth);
        Laboratoire labo = getLaboratoireByDirecteurId(directeurId);
        Long laboId = labo.getId();

        List<Postuler> fromProf = postulerRepository.findBySujet_Professeur_Laboratoire_Id(laboId);
        List<Postuler> fromCoDir = postulerRepository.findBySujet_CoDirecteur_Laboratoire_Id(laboId);

        Set<Postuler> all = new HashSet<>(fromProf);
        all.addAll(fromCoDir);

        return ResponseEntity.ok(new ArrayList<>(all));
    }

    // --- 7. Voir les résultats (ex: statut des candidatures) ---
    // Supposons que "résultat" = postulations avec statut (ex: ACCEPTÉ, REFUSÉ, EN_ATTENTE)
    @GetMapping("/resultats")
    public ResponseEntity<?> listResultats(Authentication auth) {
        return listInscrits(auth); // ou ajouter un filtre si vous avez un champ "statut"
        // Si vous avez un champ statut dans Postuler :
        // return ResponseEntity.ok(postulerRepository.findBySujet_Professeur_Laboratoire_Directeur_Id(directeurId));
    }

    // --- 8. Télécharger PV global ---
    @GetMapping("/pv")
    public ResponseEntity<?> downloadGlobalPv(Authentication auth) {
        Long directeurId = getAuthenticatedProfesseurId(auth);
        Laboratoire labo = getLaboratoireByDirecteurId(directeurId);
        Long laboId = labo.getId();

        List<Postuler> fromProf = postulerRepository.findBySujet_Professeur_Laboratoire_Id(laboId);
        List<Postuler> fromCoDir = postulerRepository.findBySujet_CoDirecteur_Laboratoire_Id(laboId);

        Set<Postuler> all = new HashSet<>(fromProf);
        all.addAll(fromCoDir);

        StringBuilder sb = new StringBuilder();
        sb.append("postulerId,candidatId,nom,prenom,email,sujetId,sujetTitre\n");

        for (Postuler p : all) {
            Candidat c = p.getCandidat();
            Sujet s = p.getSujet();
            if (s == null) continue;

            String email = (c != null && c.getUser() != null) ? c.getUser().getEmail() : "";
            String nom = (c != null) ? c.getNomCandidatAr() : "";
            String prenom = (c != null) ? c.getPrenomCandidatAr() : "";
            String titre = (s.getTitre() != null) ? s.getTitre().replaceAll("[\r\n]", " ") : "";

            sb.append(p.getId()).append(",")
              .append(c != null ? c.getId() : "").append(",")
              .append(nom).append(",")
              .append(prenom).append(",")
              .append(email).append(",")
              .append(s.getId()).append(",")
              .append(titre).append("\n");
        }

        byte[] data = sb.toString().getBytes(StandardCharsets.UTF_8);
        var resource = new org.springframework.core.io.ByteArrayResource(data);

        var headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.parseMediaType("text/csv; charset=UTF-8"));
        headers.setContentDispositionFormData("attachment", "pv_laboratoire_" + laboId + ".csv");

        return ResponseEntity.ok().headers(headers).body(resource);
    }
}