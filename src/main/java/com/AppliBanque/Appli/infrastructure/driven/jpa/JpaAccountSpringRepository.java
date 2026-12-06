package com.AppliBanque.Appli.infrastructure.driven.jpa;

// Interface fournie par Spring Data JPA
import org.springframework.data.jpa.repository.JpaRepository;

// Indique qu'un type ne peut pas être null
import org.jspecify.annotations.NonNull;

import java.util.List;

// Repository permettant de communiquer avec la table accounts
public interface JpaAccountSpringRepository
        extends JpaRepository<@NonNull AccountEntity, @NonNull String> {

    // Récupérer tous les comptes bancaires d'un client
    List<AccountEntity> findByClientId(String clientId);

}