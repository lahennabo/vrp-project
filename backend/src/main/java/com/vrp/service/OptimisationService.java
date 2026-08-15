package com.vrp.service;

import com.vrp.entite.Client;
import com.vrp.entite.Depot;
import com.vrp.entite.EtapeTournee;
import com.vrp.entite.Tournee;
import com.vrp.entite.Vehicule;
import com.vrp.optimisation.ResultatVRP;
import com.vrp.optimisation.TourneeVRP;
import com.vrp.optimisation.VRPSolveur;
import com.vrp.repository.ClientRepository;
import com.vrp.repository.DepotRepository;
import com.vrp.repository.EtapeTourneeRepository;
import com.vrp.repository.TourneeRepository;
import com.vrp.repository.VehiculeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OptimisationService {

    private static final Logger log = LoggerFactory.getLogger(OptimisationService.class);

    private final VehiculeRepository vehiculeRepository;
    private final ClientRepository clientRepository;
    private final DepotRepository depotRepository;
    private final TourneeRepository tourneeRepository;
    private final EtapeTourneeRepository etapeTourneeRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public OptimisationService(VehiculeRepository vehiculeRepository,
                               ClientRepository clientRepository,
                               DepotRepository depotRepository,
                               TourneeRepository tourneeRepository,
                               EtapeTourneeRepository etapeTourneeRepository,
                               SimpMessagingTemplate messagingTemplate) {
        this.vehiculeRepository = vehiculeRepository;
        this.clientRepository = clientRepository;
        this.depotRepository = depotRepository;
        this.tourneeRepository = tourneeRepository;
        this.etapeTourneeRepository = etapeTourneeRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Async
    public void lancerOptimisationAsync(UUID taskId) {
        try {
            // Notifier le début
            messagingTemplate.convertAndSend("/topic/optimisation/" + taskId, 
                    new MessageOptimisation("EN_COURS", "Calcul en cours..."));

            // Récupérer les données
            List<Vehicule> vehicules = vehiculeRepository.findByEstActifTrue();
            List<Client> clients = clientRepository.findByEstActifTrue();
            List<Depot> depots = depotRepository.findByEstActifTrue();

            // Créer et configurer le solveur
            VRPSolveur solveur = new VRPSolveur();
            solveur.setVehicules(vehicules);
            solveur.setClients(clients);
            solveur.setDepots(depots);

            // Résoudre le problème
            ResultatVRP resultat = solveur.resoudre();

            if ("ECHEC".equals(resultat.getStatut())) {
                messagingTemplate.convertAndSend("/topic/optimisation/" + taskId,
                        new MessageOptimisation("ERREUR", resultat.getMessage()));
                return;
            }

            // Sauvegarder les tournées en base de données
            List<Tournee> tourneesSauvegardees = sauvegarderTournees(resultat, vehicules, clients, depots);

            // Notifier la fin
            messagingTemplate.convertAndSend("/topic/optimisation/" + taskId, 
                    new MessageOptimisation("SUCCES", resultat.getMessage(), resultat, tourneesSauvegardees));

        } catch (Exception e) {
            log.error("Echec de l'optimisation {}", taskId, e);
            messagingTemplate.convertAndSend("/topic/optimisation/" + taskId, 
                    new MessageOptimisation("ERREUR", "Erreur lors de l'optimisation: " + e.getMessage()));
        }
    }

    private List<Tournee> sauvegarderTournees(ResultatVRP resultat, List<Vehicule> vehicules, 
                                             List<Client> clients, List<Depot> depots) {
        List<Tournee> tournees = new ArrayList<>();
        Map<Long, Vehicule> vehiculesParId = vehicules.stream()
                .collect(Collectors.toMap(Vehicule::getId, Function.identity()));

        for (TourneeVRP tourneeVRP : resultat.getTournees()) {
            Vehicule vehicule = vehiculesParId.get(tourneeVRP.getVehiculeId());
            if (vehicule == null) {
                log.warn("Tournee ignoree : vehicule {} introuvable", tourneeVRP.getVehiculeId());
                continue;
            }

            Tournee tournee = new Tournee();
            tournee.setVehicule(vehicule);
            tournee.setDateTournee(LocalDateTime.now());
            tournee.setDistanceTotale((double) tourneeVRP.getDistance());
            // Calculer le temps total à partir de la distance (plus précis)
            int tempsTotalMinutes = (int) Math.round(tourneeVRP.getDistance() / 1000.0 / 50.0 * 60.0);
            tournee.setTempsTotal(tempsTotalMinutes);
            // Compter le nombre de clients (exclure les dépôts de début et de fin)
            int nombreClients = 0;
            for (Integer locationIndex : tourneeVRP.getRoute()) {
                if (locationIndex >= depots.size()) {
                    nombreClients++;
                }
            }
            tournee.setNombreClients(nombreClients);
            tournee.setStatut("PLANIFIE");
            
            // Calculer le coût
            Double coutKm = vehicule.getCoutKilometre();
            tournee.setCoutTotal(coutKm != null ? coutKm * tournee.getDistanceTotale() / 1000 : 0.0);

            Tournee tourneeSauvegardee = tourneeRepository.save(tournee);
            
            // Créer les étapes de la tournée
            creerEtapesTournee(tourneeSauvegardee, tourneeVRP.getRoute(), depots, clients, resultat.getDistanceMatrix());
            
            tournees.add(tourneeSauvegardee);
        }

        return tournees;
    }

    private void creerEtapesTournee(Tournee tournee, List<Integer> route, List<Depot> depots, List<Client> clients, long[][] distanceMatrix) {
        List<EtapeTournee> etapes = new ArrayList<>();
        Vehicule vehicule = tournee.getVehicule();
        LocalTime heureCourante = vehicule != null && vehicule.getHeureDebutTravail() != null
            ? vehicule.getHeureDebutTravail()
            : LocalTime.of(8, 0); // 8h00 par défaut
        
        for (int i = 0; i < route.size(); i++) {
            EtapeTournee etape = new EtapeTournee();
            etape.setTournee(tournee);
            etape.setOrdreSequence(i);
            
            int locationIndex = route.get(i);
            
            // Calculer la distance et le temps depuis l'étape précédente
            if (i > 0) {
                int prevLocationIndex = route.get(i - 1);
                long distanceMeters = distanceMatrix[prevLocationIndex][locationIndex];
                etape.setDistancePrecedent((double) distanceMeters);
                
                // Calculer le temps en minutes (50 km/h moyen) avec arrondi correct
                double tempsMinutes = Math.round(distanceMeters / 1000.0 / 50.0 * 60.0);
                long tempsMinutesLong = (long) Math.max(1, tempsMinutes); // Minimum 1 minute
                etape.setTempsPrecedent((int) tempsMinutesLong);
                
                // Calculer l'heure d'arrivée
                heureCourante = heureCourante.plusMinutes(tempsMinutesLong);
                etape.setHeureArrivee(heureCourante);
                
                // Ajouter 5 minutes pour le service (sauf pour le retour au dépôt)
                if (i < route.size() - 1) {
                    heureCourante = heureCourante.plusMinutes(5);
                }
                etape.setHeureDepart(heureCourante);
            } else {
                // Première étape (départ du dépôt)
                etape.setHeureDepart(heureCourante);
            }
            
            if (locationIndex < depots.size()) {
                // C'est un dépôt
                etape.setDepot(depots.get(locationIndex));
                etape.setTypeEtape("DEPOT");
            } else {
                // C'est un client
                int clientIndex = locationIndex - depots.size();
                if (clientIndex < clients.size()) {
                    etape.setClient(clients.get(clientIndex));
                    etape.setTypeEtape("CLIENT");
                }
            }
            
            // Sauvegarder chaque étape en base de données
            EtapeTournee etapeSauvegardee = etapeTourneeRepository.save(etape);
            etapes.add(etapeSauvegardee);
        }
        
        tournee.setEtapes(etapes);
    }
}
