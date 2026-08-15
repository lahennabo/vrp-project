package com.vrp.service;

import com.vrp.entite.EtapeTournee;
import com.vrp.entite.Tournee;
import com.vrp.repository.EtapeTourneeRepository;
import com.vrp.repository.TourneeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TourneeService {

    private final TourneeRepository tourneeRepository;
    private final EtapeTourneeRepository etapeTourneeRepository;

    public TourneeService(TourneeRepository tourneeRepository,
                          EtapeTourneeRepository etapeTourneeRepository) {
        this.tourneeRepository = tourneeRepository;
        this.etapeTourneeRepository = etapeTourneeRepository;
    }

    public List<Tournee> obtenirToutesLesTournees() {
        return tourneeRepository.findAll();
    }

    public Optional<Tournee> obtenirTourneeParId(Long id) {
        return tourneeRepository.findById(id);
    }

    public List<Tournee> obtenirTourneesParPeriode(LocalDateTime debut, LocalDateTime fin) {
        return tourneeRepository.findByDateTourneeBetween(debut, fin);
    }

    public List<Tournee> obtenirTourneesParVehicule(Long vehiculeId) {
        return tourneeRepository.findByVehiculeId(vehiculeId);
    }

    public List<EtapeTournee> obtenirEtapes(Long tourneeId) {
        return etapeTourneeRepository.findByTourneeIdOrderByOrdreSequenceAsc(tourneeId);
    }

    public Tournee creerTournee(Tournee tournee) {
        return tourneeRepository.save(tournee);
    }

    public Tournee mettreAJourTournee(Long id, Tournee tournee) {
        tournee.setId(id);
        return tourneeRepository.save(tournee);
    }

    public void supprimerTournee(Long id) {
        tourneeRepository.deleteById(id);
    }
}
