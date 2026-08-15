package com.vrp.service;

import com.vrp.entite.Depot;
import com.vrp.repository.DepotRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DepotService {

    private final DepotRepository depotRepository;

    public DepotService(DepotRepository depotRepository) {
        this.depotRepository = depotRepository;
    }

    public List<Depot> obtenirTousLesDepots() {
        return depotRepository.findByEstActifTrue();
    }

    public Optional<Depot> obtenirDepotParId(Long id) {
        return depotRepository.findById(id);
    }

    public Depot creerDepot(Depot depot) {
        return depotRepository.save(depot);
    }

    public Depot mettreAJourDepot(Long id, Depot depot) {
        depot.setId(id);
        return depotRepository.save(depot);
    }

    public void supprimerDepot(Long id) {
        Optional<Depot> depot = depotRepository.findById(id);
        depot.ifPresent(d -> {
            d.setEstActif(false);
            depotRepository.save(d);
        });
    }
}
