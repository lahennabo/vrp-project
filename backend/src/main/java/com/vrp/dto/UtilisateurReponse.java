package com.vrp.dto;

import com.vrp.entite.Utilisateur;

import java.time.LocalDateTime;

/** Vue publique d'un utilisateur : ne contient jamais le mot de passe. */
public record UtilisateurReponse(
        Long id,
        String nomUtilisateur,
        String email,
        String role,
        Boolean estActif,
        LocalDateTime dateCreation) {

    public static UtilisateurReponse depuis(Utilisateur utilisateur) {
        return new UtilisateurReponse(
                utilisateur.getId(),
                utilisateur.getNomUtilisateur(),
                utilisateur.getEmail(),
                utilisateur.getRole(),
                utilisateur.getEstActif(),
                utilisateur.getDateCreation());
    }
}
