package com.vrp.repository;

import com.vrp.entite.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    List<Client> findByEstActifTrue();
    List<Client> findByVille(String ville);
    Optional<Client> findByNom(String nom);
}
