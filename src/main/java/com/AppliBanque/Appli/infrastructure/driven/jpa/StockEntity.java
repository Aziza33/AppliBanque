package com.AppliBanque.Appli.infrastructure.driven.jpa;

import jakarta.persistence.*;

import java.math.BigDecimal;

// Entité JPA représentant une action boursière
@Entity
@Table(name = "stocks")
public class StockEntity {

    // ========================================
    // 1. DÉCLARATION DES ATTRIBUTS
    // ========================================

    // Identifiant unique de l'action
    @Id
    @Column(name = "id", length = 26, nullable = false)
    private String id;

    // Symbole boursier unique
    @Column(name = "symbol", length = 20,
            nullable = false, unique = true)
    private String symbol;

    // Nom de l'entreprise
    @Column(name = "name", length = 100, nullable = false)
    private String name;

    // Prix de l'action en euros
    @Column(name = "price", precision = 19,
            scale = 2, nullable = false)
    private BigDecimal price;

    // Variation du cours en pourcentage
    @Column(name = "variation", precision = 10,
            scale = 2, nullable = false)
    private BigDecimal variation;


    // ========================================
    // 2. CONSTRUCTEUR VIDE
    // ========================================

    // Constructeur obligatoire pour JPA
    protected StockEntity() {
    }


    // ========================================
    // 3. CONSTRUCTEUR COMPLET
    // ========================================

    public StockEntity(
            String id,
            String symbol,
            String name,
            BigDecimal price,
            BigDecimal variation) {

        this.id = id;
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.variation = variation;
    }


    // ========================================
    // 4. GETTERS
    // ========================================

    public String getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getVariation() {
        return variation;
    }
}