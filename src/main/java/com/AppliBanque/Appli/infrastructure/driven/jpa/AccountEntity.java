package com.AppliBanque.Appli.infrastructure.driven.jpa;

import com.AppliBanque.Appli.domain.model.AccountType;

import jakarta.persistence.*;

import java.math.BigDecimal;


// Indique à JPA que cette classe représente une entité persistée en BDD
@Entity

// Associe cette classe à la table accounts dans PostgreSQL
@Table(name = "accounts")
public class AccountEntity {


    // ========================================
    // 1. DÉCLARATION DES ATTRIBUTS
    // ========================================

    // Identifiant unique du compte bancaire (ULID)
    // @Id indique la clé primaire de la table
    @Id
    @Column(name = "id", length = 26, nullable = false)
    private String id;


    // Identifiant du client propriétaire du compte
    @Column(name = "client_id", length = 26, nullable = false)
    private String clientId;


    // Solde du compte bancaire
    // precision : nombre total de chiffres
    // scale : nombre de chiffres après la virgule
    @Column(name = "balance", precision = 19, scale = 2, nullable = false)
    private BigDecimal balance;


    // Type du compte bancaire
    // STRING permet de stocker le nom de l'enum en BDD
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 30, nullable = false)
    private AccountType type;


    // Nom du compte bancaire
    @Column(name = "name", length = 100, nullable = false)
    private String name;


    // ========================================
    // 2. CONSTRUCTEUR VIDE
    // ========================================

    // Constructeur sans argument nécessaire à JPA
    // Hibernate l'utilise pour instancier les objets
    protected AccountEntity() {
    }


    // ========================================
    // 3. CONSTRUCTEUR COMPLET
    // ========================================

    // Permet de créer une entité à partir des données du compte
    public AccountEntity(
            String id,
            String clientId,
            BigDecimal balance,
            AccountType type,
            String name) {

        this.id = id;
        this.clientId = clientId;
        this.balance = balance;
        this.type = type;
        this.name = name;
    }


    // ========================================
    // 4. GETTERS
    // ========================================

    // Permettent de récupérer les données de l'entité

    public String getId() {
        return id;
    }

    public String getClientId() {
        return clientId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public AccountType getType() {
        return type;
    }

    public String getName() {
        return name;
    }
}