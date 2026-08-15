package com.vrp.optimisation;

import com.vrp.entite.Client;
import com.vrp.entite.Depot;
import com.vrp.entite.Vehicule;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VRPSolveurTest {

    private Depot depot(long id, Double latitude, Double longitude) {
        Depot depot = new Depot();
        depot.setId(id);
        depot.setLatitude(latitude);
        depot.setLongitude(longitude);
        return depot;
    }

    private Client client(long id, Double latitude, Double longitude, Double quantite) {
        Client client = new Client();
        client.setId(id);
        client.setLatitude(latitude);
        client.setLongitude(longitude);
        client.setQuantiteDemandee(quantite);
        return client;
    }

    private Vehicule vehicule(long id, Depot depot, Double capacite) {
        Vehicule vehicule = new Vehicule();
        vehicule.setId(id);
        vehicule.setDepot(depot);
        vehicule.setCapacitePoids(capacite);
        return vehicule;
    }

    @Test
    void renvoieUnEchecSansDonnees() {
        ResultatVRP resultat = new VRPSolveur().resoudre();

        assertEquals("ECHEC", resultat.getStatut());
        assertTrue(resultat.getTournees().isEmpty());
    }

    @Test
    void affecteLIdentifiantDuVehiculeEtNonSonIndex() {
        Depot depot = depot(7L, 48.8566, 2.3522);
        VRPSolveur solveur = new VRPSolveur();
        solveur.setDepots(List.of(depot));
        solveur.setClients(List.of(client(100L, 48.87, 2.36, 50.0)));
        solveur.setVehicules(List.of(vehicule(42L, depot, 1000.0)));

        ResultatVRP resultat = solveur.resoudre();

        assertEquals("SUCCES", resultat.getStatut());
        assertEquals(1, resultat.getTournees().size());
        assertEquals(42L, resultat.getTournees().get(0).getVehiculeId());
        assertTrue(resultat.getClientsNonServis().isEmpty());
    }

    @Test
    void listeLesClientsQueLaCapaciteNePermetPasDeServir() {
        Depot depot = depot(1L, 48.8566, 2.3522);
        VRPSolveur solveur = new VRPSolveur();
        solveur.setDepots(List.of(depot));
        solveur.setClients(List.of(
                client(1L, 48.87, 2.36, 90.0),
                client(2L, 48.88, 2.37, 90.0)));
        solveur.setVehicules(List.of(vehicule(1L, depot, 100.0)));

        ResultatVRP resultat = solveur.resoudre();

        assertEquals(1, resultat.getClientsNonServis().size());
        assertFalse(resultat.getTournees().isEmpty());
    }

    @Test
    void toleredesCoordonneesManquantes() {
        Depot depot = depot(1L, null, null);
        VRPSolveur solveur = new VRPSolveur();
        solveur.setDepots(List.of(depot));
        solveur.setClients(List.of(client(1L, null, null, 10.0)));
        solveur.setVehicules(List.of(vehicule(1L, depot, 1000.0)));

        ResultatVRP resultat = solveur.resoudre();

        assertEquals("SUCCES", resultat.getStatut());
        assertEquals(1, resultat.getTournees().size());
    }

    @Test
    void convertitLesMetresEnMinutesA50KmH() {
        assertEquals(60, VRPSolveur.dureeEnMinutes(50_000));
        assertEquals(12, VRPSolveur.dureeEnMinutes(10_000));
    }
}
