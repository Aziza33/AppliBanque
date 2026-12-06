package com.AppliBanque.Appli.domain.model;

import java.math.BigDecimal;

// Modèle métier représentant un compte bancaire
public record Account(

        String id,
        String clientId,
        BigDecimal balance,
        AccountType type,
        String name

) {

    // Constructeur compact : validation des données du compte
    public Account {

        // Vérifier que l'identifiant du compte est renseigné
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant du compte est obligatoire"
            );
        }

        // Vérifier que l'identifiant du client est renseigné
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant du client est obligatoire"
            );
        }

        // Vérifier que le solde est renseigné
        if (balance == null) {
            throw new IllegalArgumentException(
                    "Le solde est obligatoire"
            );
        }

        // Vérifier que le type de compte est renseigné
        if (type == null) {
            throw new IllegalArgumentException(
                    "Le type de compte est obligatoire"
            );
        }

        // Vérifier que le nom du compte est renseigné
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du compte est obligatoire"
            );
        }
    }
}