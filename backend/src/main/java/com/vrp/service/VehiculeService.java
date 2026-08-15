package com.vrp.service;

import com.vrp.entite.Vehicule;
import com.vrp.repository.VehiculeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VehiculeService {

    private final VehiculeRepository vehiculeRepository;

    public VehiculeService(VehiculeRepository vehiculeRepository) {
        this.vehiculeRepository = vehiculeRepository;
    }

    public List<Vehicule> obtenirTousLesVehicules() {
        return vehiculeRepository.findByEstActifTrue();
    }

    public Optional<Vehicule> obtenirVehiculeParId(Long id) {
        return vehiculeRepository.findById(id);
    }

    public List<Vehicule> obtenirVehiculesParDepot(Long depotId) {
        return vehiculeRepository.findByDepot_Id(depotId);
    }

    public Vehicule creerVehicule(Vehicule vehicule) {
        return vehiculeRepository.save(vehicule);
    }

    public Vehicule mettreAJourVehicule(Long id, Vehicule vehicule) {
        vehicule.setId(id);
        return vehiculeRepository.save(vehicule);
    }

    public void supprimerVehicule(Long id) {
        Optional<Vehicule> vehicule = vehiculeRepository.findById(id);
        vehicule.ifPresent(v -> {
            v.setEstActif(false);
            vehiculeRepository.save(v);
        });
    }
}
