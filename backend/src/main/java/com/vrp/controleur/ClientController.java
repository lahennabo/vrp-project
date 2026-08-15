package com.vrp.controleur;

import com.vrp.entite.Client;
import com.vrp.service.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@CrossOrigin(origins = "http://localhost:4200")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<List<Client>> obtenirTousLesClients() {
        return ResponseEntity.ok(clientService.obtenirTousLesClients());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<Client> obtenirClientParId(@PathVariable Long id) {
        return clientService.obtenirClientParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/ville/{ville}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<List<Client>> obtenirClientsParVille(@PathVariable String ville) {
        return ResponseEntity.ok(clientService.obtenirClientsParVille(ville));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Client> creerClient(@RequestBody Client client) {
        return ResponseEntity.ok(clientService.creerClient(client));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Client> mettreAJourClient(@PathVariable Long id, @RequestBody Client client) {
        return ResponseEntity.ok(clientService.mettreAJourClient(id, client));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimerClient(@PathVariable Long id) {
        clientService.supprimerClient(id);
        return ResponseEntity.ok().build();
    }
}
