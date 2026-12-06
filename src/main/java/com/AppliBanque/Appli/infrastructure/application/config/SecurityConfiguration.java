package com.AppliBanque.Appli.infrastructure.application.config;

import com.AppliBanque.Appli.domain.exception.UserNotFoundException;
import com.AppliBanque.Appli.domain.model.User;
import com.AppliBanque.Appli.domain.usecase.FindUser;
import com.AppliBanque.Appli.domain.port.PasswordHasher;

import com.AppliBanque.Appli.infrastructure.driving.security.JwtAuthenticationFilter;
import com.AppliBanque.Appli.infrastructure.driving.security.JwtTokenService;
import com.AppliBanque.Appli.infrastructure.driving.security.UserPrincipal;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    // ========================================
    // 1. AUTHENTIFICATION DES UTILISATEURS
    // ========================================

    @Bean
    public AuthenticationManager authenticationManager(
            FindUser findUser,
            PasswordHasher passwordHasher
    ) {

        return authentication -> {

            // Récupérer le login
            String login = authentication.getName();

            // Vérifier la présence du mot de passe
            if (!(authentication.getCredentials()
                    instanceof String password)) {

                throw new BadCredentialsException(
                        "Identifiants incorrects"
                );
            }

            User user;

            try {

                // Rechercher l'utilisateur dans la base
                user = findUser.execute(login);

            } catch (UserNotFoundException
                     | IllegalArgumentException e) {

                throw new BadCredentialsException(
                        "Identifiants incorrects"
                );
            }

            // Comparer le mot de passe avec son hash
            if (!passwordHasher.matches(
                    password,
                    user.password()
            )) {

                throw new BadCredentialsException(
                        "Identifiants incorrects"
                );
            }

            // Construire le principal de l'utilisateur
            UserPrincipal principal = new UserPrincipal(
                    user.login(),
                    user.clientId()
            );

            // Retourner l'utilisateur authentifié
            return new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    List.of()
            );
        };
    }

    // ========================================
    // 2. CONFIGURATION DE LA SÉCURITÉ HTTP
    // ========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtTokenService jwtTokenService
    ) throws Exception {

        http

                // Authentification par Bearer JWT,
                // sans cookie d'authentification
                .csrf(AbstractHttpConfigurer::disable)

                // Désactiver les connexions par défaut
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // Ne pas créer de session HTTP
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // ========================================
                // 3. AUTORISATIONS DES ROUTES
                // ========================================

                .authorizeHttpRequests(auth -> auth

                        // Ressources statiques publiques
                        .requestMatchers(
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico",
                                "/error"
                        ).permitAll()

                        // Pages de connexion et inscription
                        .requestMatchers(
                                "/login",
                                "/register"
                        ).permitAll()

                        // API d'authentification
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/register"
                        ).permitAll()

                        // Pages HTML sans données sensibles
                        // Les données seront chargées par
                        // Alpine.js avec le JWT
                        .requestMatchers(
                                "/accounts",
                                "/stocks"
                        ).permitAll()

                        // Documentation Swagger
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Interdire les anciennes routes
                        // de gestion globale des clients
                        .requestMatchers(
                                "/",
                                "/index",
                                "/clients",
                                "/clients/**",
                                "/api/clients",
                                "/api/clients/"
                        ).denyAll()

                        // Toutes les autres routes nécessitent
                        // une authentification JWT valide
                        .anyRequest().authenticated()
                )

                // ========================================
                // 4. GESTION DES ERREURS DE SÉCURITÉ
                // ========================================

                .exceptionHandling(exception -> exception

                        // Erreur 401 : utilisateur non authentifié
                        .authenticationEntryPoint(
                                (request, response, error) -> {

                                    response.setStatus(401);

                                    response.setContentType(
                                            "application/json;charset=UTF-8"
                                    );

                                    response.getWriter().write(
                                            "{\"message\":\"Authentification requise\"}"
                                    );
                                }
                        )

                        // Erreur 403 : accès interdit
                        .accessDeniedHandler(
                                (request, response, error) -> {

                                    response.setStatus(403);

                                    response.setContentType(
                                            "application/json;charset=UTF-8"
                                    );

                                    response.getWriter().write(
                                            "{\"message\":\"Accès interdit\"}"
                                    );
                                }
                        )
                )

                // ========================================
                // 5. FILTRE D'AUTHENTIFICATION JWT
                // ========================================

                // Vérifier le JWT avant l'authentification
                // standard de Spring Security
                .addFilterBefore(
                        new JwtAuthenticationFilter(
                                jwtTokenService
                        ),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}