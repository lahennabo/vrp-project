package com.vrp.controleur;

import com.vrp.entite.Utilisateur;
import com.vrp.service.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/inscription")
    public ResponseEntity<Utilisateur> inscrire(@RequestBody Utilisateur utilisateur) {
        Utilisateur utilisateurCree = authenticationService.inscrire(utilisateur);
        return ResponseEntity.ok(utilisateurCree);
    }

    @PostMapping("/connexion")
    public ResponseEntity<Map<String, String>> connecter(@RequestBody Map<String, String> credentials) {
        String nomUtilisateur = credentials.get("nomUtilisateur");
        String motDePasse = credentials.get("motDePasse");
        
        Map<String, String> reponse = authenticationService.connecter(nomUtilisateur, motDePasse);
        return ResponseEntity.ok(reponse);
    }
}
