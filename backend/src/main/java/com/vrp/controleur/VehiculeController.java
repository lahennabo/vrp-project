package com.vrp.controleur;

import com.vrp.entite.Depot;
import com.vrp.entite.Vehicule;
import com.vrp.service.DepotService;
import com.vrp.service.VehiculeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehicules")
@CrossOrigin(origins = "http://localhost:4200")
public class VehiculeController {

    private final VehiculeService vehiculeService;
    private final DepotService depotService;

    public VehiculeController(VehiculeService vehiculeService, DepotService depotService) {
        this.vehiculeService = vehiculeService;
        this.depotService = depotService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<List<Vehicule>> obtenirTousLesVehicules() {
        return ResponseEntity.ok(vehiculeService.obtenirTousLesVehicules());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<Vehicule> obtenirVehiculeParId(@PathVariable Long id) {
        return vehiculeService.obtenirVehiculeParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/depot/{depotId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<List<Vehicule>> obtenirVehiculesParDepot(@PathVariable Long depotId) {
        return ResponseEntity.ok(vehiculeService.obtenirVehiculesParDepot(depotId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Vehicule> creerVehicule(@RequestBody Vehicule vehicule) {
        // Handle depotId from frontend and convert to Depot object
        if (vehicule.getDepot() == null && vehicule.getDepotId() != null) {
            Optional<Depot> depot = depotService.obtenirDepotParId(vehicule.getDepotId());
            if (depot.isPresent()) {
                vehicule.setDepot(depot.get());
            }
        }
        return ResponseEntity.ok(vehiculeService.creerVehicule(vehicule));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Vehicule> mettreAJourVehicule(@PathVariable Long id, @RequestBody Vehicule vehicule) {
        // Handle depotId from frontend and convert to Depot object
        if (vehicule.getDepot() == null && vehicule.getDepotId() != null) {
            Optional<Depot> depot = depotService.obtenirDepotParId(vehicule.getDepotId());
            if (depot.isPresent()) {
                vehicule.setDepot(depot.get());
            }
        }
        return ResponseEntity.ok(vehiculeService.mettreAJourVehicule(id, vehicule));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimerVehicule(@PathVariable Long id) {
        vehiculeService.supprimerVehicule(id);
        return ResponseEntity.ok().build();
    }
}
