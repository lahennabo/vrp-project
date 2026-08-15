package com.vrp.repository;

import com.vrp.entite.EtapeTournee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EtapeTourneeRepository extends JpaRepository<EtapeTournee, Long> {
    List<EtapeTournee> findByTourneeIdOrderByOrdreSequenceAsc(Long tourneeId);
}
