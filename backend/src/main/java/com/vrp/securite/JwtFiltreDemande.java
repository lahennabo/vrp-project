package com.vrp.securite;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFiltreDemande extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtFiltreDemande(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        final String autorisationHeader = request.getHeader("Authorization");

        String nomUtilisateur = null;
        String jwt = null;

        // Un token absent, expiré, malformé ou mal signé laisse la requête anonyme :
        // c'est Spring Security qui répondra 401, plutôt qu'une erreur 500.
        if (autorisationHeader != null && autorisationHeader.startsWith("Bearer ")) {
            jwt = autorisationHeader.substring(7);
            try {
                nomUtilisateur = jwtUtil.extraireNomUtilisateur(jwt);
            } catch (JwtException | IllegalArgumentException e) {
                logger.debug("Token JWT rejeté : " + e.getMessage());
            }
        }

        if (nomUtilisateur != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(nomUtilisateur);

                if (jwtUtil.validerToken(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            } catch (UsernameNotFoundException | JwtException e) {
                logger.debug("Authentification JWT impossible : " + e.getMessage());
            }
        }

        chain.doFilter(request, response);
    }
}
