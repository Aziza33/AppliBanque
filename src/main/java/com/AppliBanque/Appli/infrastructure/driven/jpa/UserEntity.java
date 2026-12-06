package com.AppliBanque.Appli.infrastructure.driven.jpa;

import jakarta.persistence.*;

// Entité JPA associée à la table users.
@Entity
@Table(name = "users")
public class UserEntity {

    // ========================================
    // 1. DÉCLARATION DES ATTRIBUTS
    // ========================================

    @Id
    @Column(name = "id", length = 26, nullable = false)
    private String id;

    @Column(name = "login", length = 100,
            nullable = false, unique = true)
    private String login;

    // Contient uniquement le mot de passe haché.
    @Column(name = "password", length = 255, nullable = false)
    private String password;

    // Identifiant du client associé à l'utilisateur.
    @Column(name = "client_id", length = 26,
            nullable = false, unique = true)
    private String clientId;

    // ========================================
    // 2. CONSTRUCTEUR VIDE POUR JPA
    // ========================================

    protected UserEntity() {
    }

    // ========================================
    // 3. CONSTRUCTEUR COMPLET
    // ========================================

    public UserEntity(
            String id,
            String login,
            String password,
            String clientId
    ) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.clientId = clientId;
    }

    // ========================================
    // 4. GETTERS
    // ========================================

    public String getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public String getClientId() {
        return clientId;
    }
}