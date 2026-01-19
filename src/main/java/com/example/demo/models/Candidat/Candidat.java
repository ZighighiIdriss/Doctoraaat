package com.example.demo.models.Candidat;

import java.time.LocalDate;

import com.example.demo.models.auth.AuthUser;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "candidat_candidat")
@Data
public class Candidat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cne;
    private String cin;
    private String nomCandidatAr;
    private String prenomCandidatAr; // fixed typo
    @Lob
    private String adresse;
    @Lob
    private String adresseAr;
    private String sexe;
    private String villeDeNaissance;
    private String villeDeNaissanceAr;
    private String ville;
    private LocalDate dateDeNaissance;
    private String typeDeHandiCape;
    private String academie;
    private String telCandidat;
    private String pathCv;
    private String pathPhoto;
    private Integer etatDossier;
    private String situationFamiliale;
    private Boolean fonctionaire;

    @ManyToOne
    @JoinColumn(name = "pays_id", nullable = true) // mis nullable=true temporairement si erreur migration
    private Pays pays;
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private AuthUser user;
}
