package com.vrp.entite;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalTime;

@Entity
@Table(name = "etape_tournees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EtapeTournee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tournee_id", nullable = false)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Tournee tournee;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne
    @JoinColumn(name = "depot_id")
    private Depot depot;

    @Column(name = "ordre_sequence")
    private Integer ordreSequence;

    @Column(name = "heure_arrivee")
    private LocalTime heureArrivee;

    @Column(name = "heure_depart")
    private LocalTime heureDepart;

    @Column(name = "distance_precedent")
    private Double distancePrecedent;

    @Column(name = "temps_precedent")
    private Integer tempsPrecedent;

    @Column(name = "type_etape")
    private String typeEtape;
}
