package com.vrp.optimisation;

import com.vrp.entite.Client;
import com.vrp.entite.Depot;
import com.vrp.entite.Vehicule;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
public class VRPSolveur {

    private static final double VITESSE_MOYENNE_KM_H = 50.0;
    private static final long DISTANCE_PAR_DEFAUT_METRES = 10000;
    private static final double CAPACITE_PAR_DEFAUT = 1000.0;
    private static final double DEMANDE_PAR_DEFAUT = 100.0;

    private List<Depot> depots;
    private List<Client> clients;
    private List<Vehicule> vehicules;
    private long[][] distanceMatrix;
    private long[][] timeMatrix;

    private Map<Long, Integer> indexParDepotId = new HashMap<>();
    private Map<Long, Integer> indexParClientId = new HashMap<>();

    public ResultatVRP resoudre() {
        ResultatVRP resultat = new ResultatVRP();
        resultat.setTournees(new ArrayList<>());
        resultat.setClientsNonServis(new ArrayList<>());

        if (depots == null || depots.isEmpty() || clients == null || clients.isEmpty()
                || vehicules == null || vehicules.isEmpty()) {
            resultat.setStatut("ECHEC");
            resultat.setMessage("Optimisation impossible : il faut au moins un dépôt, un client et un véhicule actifs");
            resultat.setDistanceMatrix(new long[0][0]);
            return resultat;
        }

        indexerLocations();
        calculerMatricesDistances();

        resultat.setStatut("SUCCES");
        resultat.setMessage("Optimisation terminée avec succès");

        Map<Integer, List<Client>> clientsParDepot = assignerClientsAuxDepots();

        long distanceTotale = 0;
        int nombreVehiculesUtilises = 0;
        // Un véhicule ne peut servir qu'une seule tournée par optimisation
        Set<Long> vehiculesDejaUtilises = new HashSet<>();

        for (Map.Entry<Integer, List<Client>> entry : clientsParDepot.entrySet()) {
            Integer depotIndex = entry.getKey();
            Long depotId = depots.get(depotIndex).getId();

            List<Client> clientsNonAssignes = new ArrayList<>(entry.getValue());
            if (clientsNonAssignes.isEmpty()) {
                continue;
            }

            List<Vehicule> vehiculesDuDepot = vehicules.stream()
                    .filter(v -> !vehiculesDejaUtilises.contains(v.getId()))
                    .filter(v -> v.getDepot() != null && depotId.equals(v.getDepot().getId()))
                    .toList();

            if (vehiculesDuDepot.isEmpty()) {
                // Aucun véhicule rattaché à ce dépôt : utiliser ceux encore disponibles
                vehiculesDuDepot = vehicules.stream()
                        .filter(v -> !vehiculesDejaUtilises.contains(v.getId()))
                        .toList();
            }

            for (Vehicule vehicule : vehiculesDuDepot) {
                if (clientsNonAssignes.isEmpty()) {
                    break;
                }

                TourneeVRP tournee = creerTourneePourDepot(vehicule, clientsNonAssignes, depotIndex);
                if (tournee.getRoute().size() > 2) {
                    vehiculesDejaUtilises.add(vehicule.getId());
                    nombreVehiculesUtilises++;
                    distanceTotale += tournee.getDistance();
                    resultat.getTournees().add(tournee);
                }
            }

            // Clients que la capacité disponible n'a pas permis de servir
            clientsNonAssignes.forEach(c -> resultat.getClientsNonServis().add(c.getId()));
        }

        if (!resultat.getClientsNonServis().isEmpty()) {
            resultat.setMessage("Optimisation terminée : " + resultat.getClientsNonServis().size()
                    + " client(s) non servi(s), capacité ou nombre de véhicules insuffisant");
        }

        resultat.setDistanceTotale(distanceTotale);
        resultat.setNombreVehiculesUtilises(nombreVehiculesUtilises);
        resultat.setDistanceMatrix(distanceMatrix);

        return resultat;
    }

    private void indexerLocations() {
        indexParDepotId = new LinkedHashMap<>();
        indexParClientId = new LinkedHashMap<>();

        for (int i = 0; i < depots.size(); i++) {
            indexParDepotId.put(depots.get(i).getId(), i);
        }
        for (int i = 0; i < clients.size(); i++) {
            indexParClientId.put(clients.get(i).getId(), depots.size() + i);
        }
    }

    private Map<Integer, List<Client>> assignerClientsAuxDepots() {
        Map<Integer, List<Client>> clientsParDepot = new LinkedHashMap<>();

        for (Client client : clients) {
            int depotIndexLePlusProche = 0;
            double distanceMin = Double.MAX_VALUE;

            for (int i = 0; i < depots.size(); i++) {
                Depot depot = depots.get(i);
                if (!aDesCoordonnees(depot.getLatitude(), depot.getLongitude())
                        || !aDesCoordonnees(client.getLatitude(), client.getLongitude())) {
                    continue;
                }

                double distance = calculerDistanceHaversine(
                        depot.getLatitude(), depot.getLongitude(),
                        client.getLatitude(), client.getLongitude());

                if (distance < distanceMin) {
                    distanceMin = distance;
                    depotIndexLePlusProche = i;
                }
            }

            clientsParDepot.computeIfAbsent(depotIndexLePlusProche, k -> new ArrayList<>()).add(client);
        }

        return clientsParDepot;
    }

    private TourneeVRP creerTourneePourDepot(Vehicule vehicule, List<Client> clientsDisponibles, int depotIndex) {
        TourneeVRP tournee = new TourneeVRP();
        tournee.setVehiculeId(vehicule.getId());

        Depot depot = depots.get(depotIndex);
        double capaciteRestante = vehicule.getCapacitePoids() != null
                ? vehicule.getCapacitePoids()
                : CAPACITE_PAR_DEFAUT;

        List<Integer> route = new ArrayList<>();
        route.add(depotIndex);

        Double positionLat = depot.getLatitude();
        Double positionLon = depot.getLongitude();

        while (!clientsDisponibles.isEmpty()) {
            Client clientProche = null;
            double distanceMin = Double.MAX_VALUE;

            for (Client client : clientsDisponibles) {
                double demande = client.getQuantiteDemandee() != null
                        ? client.getQuantiteDemandee()
                        : DEMANDE_PAR_DEFAUT;
                if (demande > capaciteRestante) {
                    continue;
                }

                double distance = distanceEntre(positionLat, positionLon,
                        client.getLatitude(), client.getLongitude());
                if (distance < distanceMin) {
                    distanceMin = distance;
                    clientProche = client;
                }
            }

            if (clientProche == null) {
                break; // Plus aucun client compatible avec la capacité restante
            }

            clientsDisponibles.remove(clientProche);
            capaciteRestante -= clientProche.getQuantiteDemandee() != null
                    ? clientProche.getQuantiteDemandee()
                    : DEMANDE_PAR_DEFAUT;
            positionLat = clientProche.getLatitude();
            positionLon = clientProche.getLongitude();

            route.add(indexParClientId.get(clientProche.getId()));
        }

        route.add(depotIndex); // Retour au dépôt
        tournee.setRoute(route);

        long distanceTotale = 0;
        for (int i = 0; i < route.size() - 1; i++) {
            distanceTotale += distanceMatrix[route.get(i)][route.get(i + 1)];
        }
        tournee.setDistance(distanceTotale);
        tournee.setTemps(dureeEnMinutes(distanceTotale));

        return tournee;
    }

    public void calculerMatricesDistances() {
        if (indexParDepotId.isEmpty() && indexParClientId.isEmpty()) {
            indexerLocations();
        }

        int nombreLocations = depots.size() + clients.size();
        distanceMatrix = new long[nombreLocations][nombreLocations];
        timeMatrix = new long[nombreLocations][nombreLocations];

        // Distances à vol d'oiseau (Haversine) ; une implémentation réelle
        // interrogerait un service de routage comme OSRM.
        for (int i = 0; i < nombreLocations; i++) {
            for (int j = 0; j < nombreLocations; j++) {
                if (i == j) {
                    continue;
                }

                Double lat1 = latitudeDe(i);
                Double lon1 = longitudeDe(i);
                Double lat2 = latitudeDe(j);
                Double lon2 = longitudeDe(j);

                if (aDesCoordonnees(lat1, lon1) && aDesCoordonnees(lat2, lon2)) {
                    distanceMatrix[i][j] = (long) calculerDistanceHaversine(lat1, lon1, lat2, lon2);
                } else {
                    distanceMatrix[i][j] = DISTANCE_PAR_DEFAUT_METRES;
                }
                timeMatrix[i][j] = dureeEnMinutes(distanceMatrix[i][j]);
            }
        }
    }

    private Double latitudeDe(int locationIndex) {
        return locationIndex < depots.size()
                ? depots.get(locationIndex).getLatitude()
                : clients.get(locationIndex - depots.size()).getLatitude();
    }

    private Double longitudeDe(int locationIndex) {
        return locationIndex < depots.size()
                ? depots.get(locationIndex).getLongitude()
                : clients.get(locationIndex - depots.size()).getLongitude();
    }

    /** Une coordonnée nulle, NaN ou (0,0) est considérée comme non renseignée. */
    private boolean aDesCoordonnees(Double latitude, Double longitude) {
        return latitude != null && longitude != null
                && !Double.isNaN(latitude) && !Double.isNaN(longitude)
                && (latitude != 0.0 || longitude != 0.0);
    }

    /** Distance en mètres, avec une valeur de repli si une coordonnée manque. */
    private double distanceEntre(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (!aDesCoordonnees(lat1, lon1) || !aDesCoordonnees(lat2, lon2)) {
            return DISTANCE_PAR_DEFAUT_METRES;
        }
        return calculerDistanceHaversine(lat1, lon1, lat2, lon2);
    }

    /** Convertit une distance en mètres en durée de trajet en minutes. */
    public static long dureeEnMinutes(long distanceMetres) {
        return Math.round(distanceMetres / 1000.0 / VITESSE_MOYENNE_KM_H * 60.0);
    }

    private double calculerDistanceHaversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Rayon de la Terre en km

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c * 1000; // Distance en mètres
    }
}
