package com.vrp.controleur;

import com.vrp.service.OptimisationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/optimisation")
@CrossOrigin(origins = "http://localhost:4200")
public class OptimisationController {

    private final OptimisationService optimisationService;

    public OptimisationController(OptimisationService optimisationService) {
        this.optimisationService = optimisationService;
    }

    /**
     * Le client peut fournir le taskId afin de s'abonner au topic STOMP
     * avant le début du calcul et ne perdre aucun message.
     */
    @PostMapping("/lancer")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> lancerOptimisation(
            @RequestParam(required = false) UUID taskId) {
        UUID identifiantTache = taskId != null ? taskId : UUID.randomUUID();
        optimisationService.lancerOptimisationAsync(identifiantTache);
        
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of(
                        "message", "Calcul d'optimisation lancé",
                        "taskId", identifiantTache.toString()
                ));
    }
}
