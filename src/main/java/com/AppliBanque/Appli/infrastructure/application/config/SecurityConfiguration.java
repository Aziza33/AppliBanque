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

            String login = authentication.getName();

            if (!(authentication.getCredentials()
                    instanceof String password)) {

                throw new BadCredentialsException(
                        "Identifiants incorrects"
                );
            }

            User user;

            try {

                user = findUser.execute(login);

            } catch (UserNotFoundException
                     | IllegalArgumentException e) {

                throw new BadCredentialsException(
                        "Identifiants incorrects"
                );
            }

            // Vérifier le mot de passe
            if (!passwordHasher.matches(
                    password,
                    user.password()
            )) {

                throw new BadCredentialsException(
                        "Identifiants incorrects"
                );
            }

            // Construire le principal authentifié
            UserPrincipal principal = new UserPrincipal(
                    user.login(),
                    user.clientId()
            );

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

                // Authentification par Bearer JWT
                .csrf(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // Pas de session HTTP côté serveur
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

                        // Pages publiques et navigation
                        .requestMatchers(
                                "/",
                                "/index",
                                "/login",
                                "/register"
                        ).permitAll()

                        // API d'authentification
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/register"
                        ).permitAll()

                        // Structures HTML sans données sensibles
                        // Les données sont chargées avec le JWT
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

                        // Interdire les anciennes routes clients
                        .requestMatchers(
                                "/clients",
                                "/clients/**",
                                "/api/clients",
                                "/api/clients/"
                        ).denyAll()

                        // Toutes les autres routes
                        // nécessitent un JWT valide
                        .anyRequest().authenticated()
                )

                // ========================================
                // 4. GESTION DES ERREURS
                // ========================================

                .exceptionHandling(exception -> exception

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
                // 5. FILTRE JWT
                // ========================================

                .addFilterBefore(
                        new JwtAuthenticationFilter(
                                jwtTokenService
                        ),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}