package com.AppliBanque.Appli.domain.usecase;

import com.AppliBanque.Appli.domain.model.Client;
import com.AppliBanque.Appli.domain.model.User;

import com.AppliBanque.Appli.domain.port.UserRepository;
import com.AppliBanque.Appli.domain.port.PasswordHasher;

import com.AppliBanque.Appli.domain.exception.UserAlreadyExistsException;

import com.github.f4b6a3.ulid.UlidCreator;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class CreateUser {

    // ========================================
    // 1. DÉCLARATION DES DÉPENDANCES
    // ========================================

    private final UserRepository userRepository;
    private final CreateClient createClient;
    private final PasswordHasher passwordHasher;

    // ========================================
    // 2. INJECTION DES DÉPENDANCES
    // ========================================

    public CreateUser(
            UserRepository userRepository,
            CreateClient createClient,
            PasswordHasher passwordHasher
    ) {
        this.userRepository = userRepository;
        this.createClient = createClient;
        this.passwordHasher = passwordHasher;
    }

    // ========================================
    // 3. CRÉATION D'UN UTILISATEUR
    // ========================================

    public User execute(
            String login,
            String password,
            String firstName,
            String lastName
    ) {

        // ----------------------------------------
        // 3.1. Validation du login
        // ----------------------------------------

        if (login == null || login.isBlank()) {

            throw new IllegalArgumentException(
                    "Le login est obligatoire"
            );
        }

        // Normaliser le login pour éviter les doublons
        // liés aux majuscules et aux espaces.
        String normalizedLogin = login.trim()
                .toLowerCase(Locale.ROOT);

        if (normalizedLogin.length() < 3
                || normalizedLogin.length() > 100) {

            throw new IllegalArgumentException(
                    "Le login doit contenir entre 3 et 100 caractères"
            );
        }

        // ----------------------------------------
        // 3.2. Validation du mot de passe
        // ----------------------------------------

        if (password == null || password.isBlank()) {

            throw new IllegalArgumentException(
                    "Le mot de passe est obligatoire"
            );
        }

        if (password.length() < 8) {

            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères"
            );
        }

        // BCrypt accepte au maximum 72 octets.
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Le mot de passe ne doit pas dépasser 72 octets"
            );
        }

        // ----------------------------------------
        // 3.3. Vérification des doublons
        // ----------------------------------------

        if (userRepository.existsByLogin(normalizedLogin)) {

            throw new UserAlreadyExistsException(
                    "Ce login est déjà utilisé"
            );
        }

        // ----------------------------------------
        // 3.4. Hachage du mot de passe
        // ----------------------------------------

        String hashedPassword = passwordHasher.hash(password);

        // ----------------------------------------
        // 3.5. Création du client associé
        // ----------------------------------------

        // Réutiliser notre use case existant (DRY).
        Client client = createClient.execute(
                firstName,
                lastName
        );

        // ----------------------------------------
        // 3.6. Génération de l'identifiant ULID
        // ----------------------------------------

        String id = UlidCreator.getUlid().toString();

        // ----------------------------------------
        // 3.7. Création de l'utilisateur
        // ----------------------------------------

        User user = new User(
                id,
                normalizedLogin,
                hashedPassword,
                client.id()
        );

        // ----------------------------------------
        // 3.8. Enregistrement de l'utilisateur
        // ----------------------------------------

        return userRepository.save(user);
    }
}