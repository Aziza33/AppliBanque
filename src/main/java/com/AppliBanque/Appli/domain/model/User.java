package com.AppliBanque.Appli.domain.model;

public record User(
        String id,
        String login,
        String password,
        String clientId
) {

    // ========================================
    // VALIDATION DES DONNÉES MÉTIER
    // ========================================

    public User {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "ID utilisateur obligatoire"
            );
        }

        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException(
                    "Identifiant de connexion obligatoire"
            );
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Mot de passe obligatoire"
            );
        }

        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException(
                    "ID client obligatoire"
            );
        }
    }

    // Éviter d'afficher le mot de passe dans les logs.
    @Override
    public String toString() {
        return "User[id=" + id
                + ", login=" + login
                + ", clientId=" + clientId + "]";
    }
}