package com.vrp.optimisation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TourneeVRP {
    /** Identifiant en base du véhicule affecté à la tournée. */
    private Long vehiculeId;
    private List<Integer> route;
    private long distance;
    private long temps;
}
