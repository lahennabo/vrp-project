package com.vrp.controleur;

import com.vrp.dto.InscriptionRequete;
import com.vrp.dto.UtilisateurReponse;
import com.vrp.service.AuthenticationService;
import jakarta.validation.Valid;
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
    public ResponseEntity<UtilisateurReponse> inscrire(@Valid @RequestBody InscriptionRequete requete) {
        return ResponseEntity.ok(UtilisateurReponse.depuis(authenticationService.inscrire(requete)));
    }

    @PostMapping("/connexion")
    public ResponseEntity<Map<String, String>> connecter(@RequestBody Map<String, String> credentials) {
        String nomUtilisateur = credentials.get("nomUtilisateur");
        String motDePasse = credentials.get("motDePasse");
        
        Map<String, String> reponse = authenticationService.connecter(nomUtilisateur, motDePasse);
        return ResponseEntity.ok(reponse);
    }
}
