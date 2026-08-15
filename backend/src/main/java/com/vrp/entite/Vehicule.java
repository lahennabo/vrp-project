package com.vrp.entite;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "vehicules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String immatriculation;

    @Column(nullable = false)
    private String modele;

    @Column(name = "capacite_poids")
    private Double capacitePoids;

    @Column(name = "capacite_volume")
    private Double capaciteVolume;

    @ManyToOne
    @JoinColumn(name = "depot_id", nullable = false)
    private Depot depot;

    @Transient
    private Long depotId;

    @Column(name = "heure_debut_travail")
    private LocalTime heureDebutTravail;

    @Column(name = "heure_fin_travail")
    private LocalTime heureFinTravail;

    @Column(name = "temps_service_max")
    private Integer tempsServiceMax;

    @Column(name = "cout_kilometre")
    private Double coutKilometre;

    @Column(name = "est_actif")
    private Boolean estActif = true;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
}
