package com.vrp.repository;

import com.vrp.entite.Depot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepotRepository extends JpaRepository<Depot, Long> {
    List<Depot> findByEstActifTrue();
    Optional<Depot> findByNom(String nom);
}
