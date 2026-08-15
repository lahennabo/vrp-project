package com.vrp.controleur;

import com.vrp.entite.EtapeTournee;
import com.vrp.entite.Tournee;
import com.vrp.service.TourneeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tournees")
@CrossOrigin(origins = "http://localhost:4200")
public class TourneeController {

    private final TourneeService tourneeService;

    public TourneeController(TourneeService tourneeService) {
        this.tourneeService = tourneeService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<List<Tournee>> obtenirToutesLesTournees() {
        return ResponseEntity.ok(tourneeService.obtenirToutesLesTournees());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<Tournee> obtenirTourneeParId(@PathVariable Long id) {
        return tourneeService.obtenirTourneeParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/etapes")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<List<EtapeTournee>> obtenirEtapes(@PathVariable Long id) {
        return ResponseEntity.ok(tourneeService.obtenirEtapes(id));
    }

    @GetMapping("/periode")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<List<Tournee>> obtenirTourneesParPeriode(
            @RequestParam LocalDateTime debut,
            @RequestParam LocalDateTime fin) {
        return ResponseEntity.ok(tourneeService.obtenirTourneesParPeriode(debut, fin));
    }

    @GetMapping("/vehicule/{vehiculeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<List<Tournee>> obtenirTourneesParVehicule(@PathVariable Long vehiculeId) {
        return ResponseEntity.ok(tourneeService.obtenirTourneesParVehicule(vehiculeId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Tournee> creerTournee(@RequestBody Tournee tournee) {
        return ResponseEntity.ok(tourneeService.creerTournee(tournee));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Tournee> mettreAJourTournee(@PathVariable Long id, @RequestBody Tournee tournee) {
        return ResponseEntity.ok(tourneeService.mettreAJourTournee(id, tournee));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimerTournee(@PathVariable Long id) {
        tourneeService.supprimerTournee(id);
        return ResponseEntity.ok().build();
    }
}
