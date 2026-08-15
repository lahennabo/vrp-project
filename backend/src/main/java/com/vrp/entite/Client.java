package com.vrp.entite;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "clients")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String adresse;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "code_postal")
    private String codePostal;

    @Column(name = "ville")
    private String ville;

    @Column(name = "pays")
    private String pays;

    @Column(name = "quantite_demandee")
    private Double quantiteDemandee;

    @Column(name = "fenetre_debut")
    private LocalTime fenetreDebut;

    @Column(name = "fenetre_fin")
    private LocalTime fenetreFin;

    @Column(name = "temps_service")
    private Integer tempsService;

    @Column(name = "priorite")
    private Integer priorite;

    @Column(name = "telephone")
    private String telephone;

    @Column(name = "email")
    private String email;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @Column(name = "est_actif")
    private Boolean estActif = true;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
}
