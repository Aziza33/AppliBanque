package com.AppliBanque.Appli.infrastructure.driving.rest;

import com.AppliBanque.Appli.domain.model.User;
import com.AppliBanque.Appli.domain.usecase.CreateUser;
import com.AppliBanque.Appli.domain.usecase.FindUser;

import com.AppliBanque.Appli.infrastructure.driving.rest.dto.RegisterRequest;
import com.AppliBanque.Appli.infrastructure.driving.rest.dto.LoginRequest;
import com.AppliBanque.Appli.infrastructure.driving.rest.dto.AuthResponse;

import com.AppliBanque.Appli.infrastructure.driving.security.JwtTokenService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // ========================================
    // 1. DÉCLARATION DES DÉPENDANCES
    // ========================================

    private final CreateUser createUser;
    private final FindUser findUser;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    // ========================================
    // 2. INJECTION DES DÉPENDANCES
    // ========================================

    public AuthController(
            CreateUser createUser,
            FindUser findUser,
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService
    ) {
        this.createUser = createUser;
        this.findUser = findUser;
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    // ========================================
    // 3. INSCRIPTION D'UN UTILISATEUR
    // ========================================

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {

        // Créer l'utilisateur et son client associé
        User user = createUser.execute(
                request.login(),
                request.password(),
                request.firstName(),
                request.lastName()
        );

        // Retourner le JWT avec un statut HTTP 201
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createAuthResponse(user));
    }

    // ========================================
    // 4. CONNEXION D'UN UTILISATEUR
    // ========================================

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        // Respecter la limite de BCrypt
        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadCredentialsException(
                    "Identifiants incorrects"
            );
        }

        // Vérifier le login et le mot de passe
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.login(),
                        request.password()
                )
        );

        // Récupérer l'utilisateur authentifié
        User user = findUser.execute(request.login());

        // Retourner le JWT avec un statut HTTP 200
        return ResponseEntity.ok(
                createAuthResponse(user)
        );
    }

    // ========================================
    // 5. CONSTRUIRE LA RÉPONSE JWT (DRY)
    // ========================================

    private AuthResponse createAuthResponse(User user) {

        String token = jwtTokenService.generateToken(user);

        return new AuthResponse(
                token,
                user.login(),
                user.clientId()
        );
    }
}