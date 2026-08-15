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

    @PostMapping("/lancer")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> lancerOptimisation() {
        UUID taskId = UUID.randomUUID();
        optimisationService.lancerOptimisationAsync(taskId);
        
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of(
                        "message", "Calcul d'optimisation lancé",
                        "taskId", taskId.toString()
                ));
    }

    @GetMapping("/statut/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<Map<String, String>> obtenirStatut(@PathVariable UUID taskId) {
        return ResponseEntity.ok(Map.of(
                "message", "Tâche en cours",
                "taskId", taskId.toString()
        ));
    }
}
