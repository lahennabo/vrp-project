package com.vrp.repository;

import com.vrp.entite.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findByEstActifTrue();
    List<Vehicule> findByDepot_Id(Long depotId);
    Optional<Vehicule> findByImmatriculation(String immatriculation);
}
