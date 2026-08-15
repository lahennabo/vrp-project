package com.vrp.service;

import com.vrp.dto.InscriptionRequete;
import com.vrp.entite.Utilisateur;
import com.vrp.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import com.vrp.securite.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthenticationService {

    private static final String ROLE_PAR_DEFAUT = "CLIENT";

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthenticationService(UtilisateurRepository utilisateurRepository,
                                 PasswordEncoder passwordEncoder,
                                 AuthenticationManager authenticationManager,
                                 JwtUtil jwtUtil) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    /** Crée un compte : le rôle est toujours CLIENT, jamais celui demandé par l'appelant. */
    public Utilisateur inscrire(InscriptionRequete requete) {
        if (utilisateurRepository.existsByNomUtilisateur(requete.getNomUtilisateur())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nom d'utilisateur déjà utilisé");
        }
        if (utilisateurRepository.existsByEmail(requete.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email déjà utilisé");
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNomUtilisateur(requete.getNomUtilisateur());
        utilisateur.setEmail(requete.getEmail());
        utilisateur.setMotDePasse(passwordEncoder.encode(requete.getMotDePasse()));
        utilisateur.setRole(ROLE_PAR_DEFAUT);
        utilisateur.setEstActif(true);

        return utilisateurRepository.save(utilisateur);
    }

    public Map<String, String> connecter(String nomUtilisateur, String motDePasse) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(nomUtilisateur, motDePasse)
        );

        Utilisateur utilisateur = utilisateurRepository.findByNomUtilisateur(nomUtilisateur)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides"));

        String token = jwtUtil.genererToken(utilisateur);

        Map<String, String> reponse = new HashMap<>();
        reponse.put("token", token);
        reponse.put("role", utilisateur.getRole());
        reponse.put("nomUtilisateur", utilisateur.getNomUtilisateur());

        return reponse;
    }
}
