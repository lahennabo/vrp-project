package com.vrp.service;

import com.vrp.entite.Tournee;
import com.vrp.optimisation.ResultatVRP;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageOptimisation {
    private String statut;
    private String message;
    private ResultatVRP resultat;
    private List<Tournee> tournees;

    public MessageOptimisation(String statut, String message) {
        this.statut = statut;
        this.message = message;
    }
}
