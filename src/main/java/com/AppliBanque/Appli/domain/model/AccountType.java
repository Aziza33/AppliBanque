package com.AppliBanque.Appli.domain.model;

import java.util.List;

// Les différents types de comptes bancaires autorisés
public enum AccountType {

    // Compte du quotidien
    CURRENT(
            "Compte courant",
            List.of(
                    "Compte courant"
            )
    ),

    // Comptes d'épargne
    LIVRET_A(
            "Livret A",
            List.of("Livret A")
    ),

    LDDS(
            "Livret de développement durable et solidaire",
            List.of("LDDS")
    ),

    LEP(
            "Livret d'épargne populaire",
            List.of("Livret d'épargne populaire")
    ),

    LIVRET_JEUNE(
            "Livret Jeune",
            List.of("Livret Jeune")
    ),

    // Épargne logement
    PEL(
            "Plan épargne logement",
            List.of("Plan épargne logement")
    ),

    // Comptes d'investissement
    PEA(
            "Plan d'épargne en actions",
            List.of("Plan d'épargne en actions")
    ),

    CTO(
            "Compte-titres ordinaire",
            List.of("Compte-titres ordinaire")
    );

    // ========================================
    // 1. ATTRIBUTS
    // ========================================

    // Libellé du type de compte
    private final String label;

    // Liste des noms autorisés pour ce type de compte
    private final List<String> allowedNames;

    // ========================================
    // 2. CONSTRUCTEUR
    // ========================================

    AccountType(String label, List<String> allowedNames) {

        this.label = label;
        this.allowedNames = allowedNames;
    }

    // ========================================
    // 3. GETTERS
    // ========================================

    public String getLabel() {
        return label;
    }

    public List<String> getAllowedNames() {
        return allowedNames;
    }

    // ========================================
    // 4. VÉRIFICATION DU NOM DU COMPTE
    // ========================================

    public boolean isNameAllowed(String name) {

        // Vérifier si le nom appartient à la liste
        // des noms autorisés pour ce type de compte.
        return allowedNames.contains(name);
    }
}