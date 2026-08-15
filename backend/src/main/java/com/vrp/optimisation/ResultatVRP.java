package com.vrp.optimisation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultatVRP {
    private List<TourneeVRP> tournees;
    private long distanceTotale;
    private int nombreVehiculesUtilises;
    private String statut;
    private String message;
    private long[][] distanceMatrix;
}
