package com.AppliBanque.Appli.domain.model;

import java.math.BigDecimal;

// Modèle métier représentant une action boursière
public record Stock(

        String id,
        String symbol,
        String name,
        BigDecimal price,
        BigDecimal variation

) {

    // Constructeur compact : validation des règles métier
    public Stock {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant est obligatoire"
            );
        }

        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException(
                    "Le symbole boursier est obligatoire"
            );
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom de l'entreprise est obligatoire"
            );
        }

        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Le prix doit être strictement positif"
            );
        }

        if (variation == null) {
            throw new IllegalArgumentException(
                    "La variation est obligatoire"
            );
        }
    }
}