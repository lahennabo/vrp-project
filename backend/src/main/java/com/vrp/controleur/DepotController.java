package com.vrp.controleur;

import com.vrp.entite.Depot;
import com.vrp.service.DepotService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/depots")
@CrossOrigin(origins = "http://localhost:4200")
public class DepotController {

    private final DepotService depotService;

    public DepotController(DepotService depotService) {
        this.depotService = depotService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<List<Depot>> obtenirTousLesDepots() {
        return ResponseEntity.ok(depotService.obtenirTousLesDepots());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<Depot> obtenirDepotParId(@PathVariable Long id) {
        return depotService.obtenirDepotParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Depot> creerDepot(@RequestBody Depot depot) {
        return ResponseEntity.ok(depotService.creerDepot(depot));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Depot> mettreAJourDepot(@PathVariable Long id, @RequestBody Depot depot) {
        return ResponseEntity.ok(depotService.mettreAJourDepot(id, depot));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimerDepot(@PathVariable Long id) {
        depotService.supprimerDepot(id);
        return ResponseEntity.ok().build();
    }
}
