package com.vrp.repository;

import com.vrp.entite.Tournee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TourneeRepository extends JpaRepository<Tournee, Long> {
    List<Tournee> findByDateTourneeBetween(LocalDateTime debut, LocalDateTime fin);
    List<Tournee> findByVehiculeId(Long vehiculeId);
    List<Tournee> findByStatut(String statut);
}
