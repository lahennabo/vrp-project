package com.vrp.optimisation;

import com.vrp.entite.Client;
import com.vrp.entite.Depot;
import com.vrp.entite.Vehicule;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class VRPSolveur {

    private List<Depot> depots;
    private List<Client> clients;
    private List<Vehicule> vehicules;
    private long[][] distanceMatrix;
    private long[][] timeMatrix;

    public ResultatVRP resoudre() {
        calculerMatricesDistances();

        ResultatVRP resultat = new ResultatVRP();
        resultat.setTournees(new ArrayList<>());
        resultat.setStatut("SUCCES");
        resultat.setMessage("Optimisation terminée avec succès");

        // Étape 1 : Assigner chaque client au dépôt le plus proche
        Map<Integer, List<Client>> clientsParDepot = assignerClientsAuxDepots();

        // Étape 2 : Pour chaque dépôt, créer des tournées avec ses clients
        long distanceTotale = 0;
        int nombreVehiculesUtilises = 0;

        for (Map.Entry<Integer, List<Client>> entry : clientsParDepot.entrySet()) {
            Integer depotIndex = entry.getKey();
            List<Client> clientsDuDepot = entry.getValue();

            if (clientsDuDepot.isEmpty()) {
                continue;
            }

            // Trouver les véhicules assignés à ce dépôt
            List<Vehicule> vehiculesDuDepot = vehicules.stream()
                .filter(v -> v.getDepot() != null && depots.indexOf(v.getDepot()) == depotIndex)
                .toList();

            if (vehiculesDuDepot.isEmpty()) {
                // Si aucun véhicule n'est assigné, utiliser tous les véhicules
                vehiculesDuDepot = vehicules;
            }

            // Créer des tournées pour ce dépôt
            List<Client> clientsNonAssignes = new ArrayList<>(clientsDuDepot);

            for (Vehicule vehicule : vehiculesDuDepot) {
                if (clientsNonAssignes.isEmpty()) {
                    break;
                }

                TourneeVRP tournee = creerTourneePourDepot(vehicule, clientsNonAssignes, depotIndex);
                if (tournee.getRoute().size() > 1) {
                    nombreVehiculesUtilises++;
                    distanceTotale += tournee.getDistance();
                    resultat.getTournees().add(tournee);
                }
            }
        }

        resultat.setDistanceTotale(distanceTotale);
        resultat.setNombreVehiculesUtilises(nombreVehiculesUtilises);
        resultat.setDistanceMatrix(distanceMatrix);

        return resultat;
    }

    private Map<Integer, List<Client>> assignerClientsAuxDepots() {
        Map<Integer, List<Client>> clientsParDepot = new HashMap<>();

        for (Client client : clients) {
            int depotIndexLePlusProche = 0;
            double distanceMin = Double.MAX_VALUE;

            for (int i = 0; i < depots.size(); i++) {
                Depot depot = depots.get(i);
                double distance = calculerDistance(
                    depot.getLatitude() != null ? depot.getLatitude() : 0.0,
                    depot.getLongitude() != null ? depot.getLongitude() : 0.0,
                    client.getLatitude() != null ? client.getLatitude() : 0.0,
                    client.getLongitude() != null ? client.getLongitude() : 0.0
                );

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
        tournee.setVehiculeId(vehicule.getId().intValue());
        tournee.setRoute(new ArrayList<>());

        // Utiliser le dépôt spécifié par index
        Depot depot = depots.get(depotIndex);
        double capaciteRestante = vehicule.getCapacitePoids() != null ? vehicule.getCapacitePoids() : 1000.0;

        List<Integer> route = new ArrayList<>();
        route.add(depotIndex); // Index du dépôt spécifié

        List<Client> clientsAssignes = new ArrayList<>();
        double positionLat = depot.getLatitude() != null ? depot.getLatitude() : 0.0;
        double positionLon = depot.getLongitude() != null ? depot.getLongitude() : 0.0;

        while (!clientsDisponibles.isEmpty()) {
            // Trouver le client le plus proche qui respecte la capacité
            Client clientProche = null;
            double distanceMin = Double.MAX_VALUE;

            for (Client client : clientsDisponibles) {
                double demande = client.getQuantiteDemandee() != null ? client.getQuantiteDemandee() : 100.0;
                if (demande <= capaciteRestante) {
                    double distance = calculerDistance(positionLat, positionLon,
                            client.getLatitude() != null ? client.getLatitude() : 0.0,
                            client.getLongitude() != null ? client.getLongitude() : 0.0);
                    if (distance < distanceMin) {
                        distanceMin = distance;
                        clientProche = client;
                    }
                }
            }

            if (clientProche == null) {
                break; // Plus de clients possibles avec la capacité restante
            }

            clientsAssignes.add(clientProche);
            clientsDisponibles.remove(clientProche);
            capaciteRestante -= clientProche.getQuantiteDemandee() != null ? clientProche.getQuantiteDemandee() : 100.0;
            positionLat = clientProche.getLatitude() != null ? clientProche.getLatitude() : 0.0;
            positionLon = clientProche.getLongitude() != null ? clientProche.getLongitude() : 0.0;
            
            // Ajouter l'index du client dans la route
            int clientIndex = depots.size() + clients.indexOf(clientProche);
            route.add(clientIndex);
        }

        // Retourner au dépôt
        route.add(depotIndex);
        tournee.setRoute(route);

        // Calculer la distance totale de la tournée
        long distanceTotale = 0;
        for (int i = 0; i < route.size() - 1; i++) {
            distanceTotale += distanceMatrix[route.get(i)][route.get(i + 1)];
        }
        tournee.setDistance(distanceTotale);
        tournee.setTemps((long)(distanceTotale / 50.0 * 60.0)); // 50 km/h moyen

        return tournee;
    }

    private TourneeVRP creerTournee(Vehicule vehicule, List<Client> clientsDisponibles) {
        TourneeVRP tournee = new TourneeVRP();
        tournee.setVehiculeId(vehicule.getId().intValue());
        tournee.setRoute(new ArrayList<>());

        // Commencer par le dépôt
        Depot depot = vehicule.getDepot();
        double capaciteRestante = vehicule.getCapacitePoids() != null ? vehicule.getCapacitePoids() : 1000.0;

        List<Integer> route = new ArrayList<>();
        route.add(0); // Index du dépôt

        List<Client> clientsAssignes = new ArrayList<>();
        double positionLat = depot.getLatitude() != null ? depot.getLatitude() : 0.0;
        double positionLon = depot.getLongitude() != null ? depot.getLongitude() : 0.0;

        while (!clientsDisponibles.isEmpty()) {
            // Trouver le client le plus proche qui respecte la capacité
            Client clientProche = null;
            double distanceMin = Double.MAX_VALUE;

            for (Client client : clientsDisponibles) {
                double demande = client.getQuantiteDemandee() != null ? client.getQuantiteDemandee() : 100.0;
                if (demande <= capaciteRestante) {
                    double distance = calculerDistance(positionLat, positionLon,
                            client.getLatitude() != null ? client.getLatitude() : 0.0,
                            client.getLongitude() != null ? client.getLongitude() : 0.0);
                    if (distance < distanceMin) {
                        distanceMin = distance;
                        clientProche = client;
                    }
                }
            }

            if (clientProche == null) {
                break; // Plus de clients possibles avec la capacité restante
            }

            clientsAssignes.add(clientProche);
            clientsDisponibles.remove(clientProche);
            capaciteRestante -= clientProche.getQuantiteDemandee() != null ? clientProche.getQuantiteDemandee() : 100.0;
            positionLat = clientProche.getLatitude() != null ? clientProche.getLatitude() : 0.0;
            positionLon = clientProche.getLongitude() != null ? clientProche.getLongitude() : 0.0;
            
            // Ajouter l'index du client dans la route
            int clientIndex = depots.size() + clients.indexOf(clientProche);
            route.add(clientIndex);
        }

        // Retourner au dépôt
        route.add(0);
        tournee.setRoute(route);

        // Calculer la distance totale de la tournée
        long distanceTotale = 0;
        for (int i = 0; i < route.size() - 1; i++) {
            distanceTotale += distanceMatrix[route.get(i)][route.get(i + 1)];
        }
        tournee.setDistance(distanceTotale);
        tournee.setTemps((long)(distanceTotale / 50.0 * 60.0)); // 50 km/h moyen

        return tournee;
    }

    private double calculerDistance(double lat1, double lon1, double lat2, double lon2) {
        return calculerDistanceHaversine(lat1, lon1, lat2, lon2);
    }

    public void calculerMatricesDistances() {
        int nombreLocations = depots.size() + clients.size();
        distanceMatrix = new long[nombreLocations][nombreLocations];
        timeMatrix = new long[nombreLocations][nombreLocations];

        // Pour l'instant, utiliser une distance euclidienne simplifiée
        // Dans une implémentation réelle, utiliser l'API OSRM
        for (int i = 0; i < nombreLocations; i++) {
            for (int j = 0; j < nombreLocations; j++) {
                if (i == j) {
                    distanceMatrix[i][j] = 0;
                    timeMatrix[i][j] = 0;
                } else {
                    double lat1, lon1, lat2, lon2;

                    if (i < depots.size()) {
                        lat1 = depots.get(i).getLatitude();
                        lon1 = depots.get(i).getLongitude();
                    } else {
                        lat1 = clients.get(i - depots.size()).getLatitude();
                        lon1 = clients.get(i - depots.size()).getLongitude();
                    }

                    if (j < depots.size()) {
                        lat2 = depots.get(j).getLatitude();
                        lon2 = depots.get(j).getLongitude();
                    } else {
                        lat2 = clients.get(j - depots.size()).getLatitude();
                        lon2 = clients.get(j - depots.size()).getLongitude();
                    }

                    if (lat1 != 0.0 &&!Double.isNaN(lat1) && lon1 != 0.0 && !Double.isNaN(lon1) && 
                        lat2 != 0.0 && !Double.isNaN(lat2) && lon2 != 0.0 && !Double.isNaN(lon2)) {
                        distanceMatrix[i][j] = (long) calculerDistanceHaversine(lat1, lon1, lat2, lon2);
                        timeMatrix[i][j] = (long) (distanceMatrix[i][j] / 50 * 60); // 50 km/h moyen
                    } else {
                        distanceMatrix[i][j] = 10000; // Distance par défaut
                        timeMatrix[i][j] = 120; // 2 heures par défaut
                    }
                }
            }
        }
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
