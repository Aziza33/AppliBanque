package com.AppliBanque.Appli.domain.port;

import com.AppliBanque.Appli.domain.model.User;

import java.util.Optional;

public interface UserRepository {

    // Enregistrer un nouvel utilisateur.
    User save(User user);

    // Rechercher un utilisateur par son identifiant.
    Optional<User> findById(String id);

    // Rechercher un utilisateur par son login.
    Optional<User> findByLogin(String login);

    // Vérifier si un login est déjà utilisé.
    boolean existsByLogin(String login);

    // Vérifier si un client possède déjà un utilisateur.
    boolean existsByClientId(String clientId);
}