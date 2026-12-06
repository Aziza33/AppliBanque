package com.AppliBanque.Appli.infrastructure.driven.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

// Repository Spring Data JPA associé à la table users.
public interface JpaUserSpringRepository
        extends JpaRepository<@NonNull UserEntity, @NonNull String> {

    // Rechercher un utilisateur par son login.
    Optional<UserEntity> findByLogin(String login);

    // Vérifier si un login est déjà utilisé.
    boolean existsByLogin(String login);

    // Vérifier si un client possède déjà un utilisateur.
    boolean existsByClientId(String clientId);
}