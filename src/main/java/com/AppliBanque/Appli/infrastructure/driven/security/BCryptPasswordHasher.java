package com.AppliBanque.Appli.infrastructure.driven.security;

import com.AppliBanque.Appli.domain.port.PasswordHasher;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

// Adaptateur chargé du hachage des mots de passe.
@Component
public class BCryptPasswordHasher implements PasswordHasher {

    // ========================================
    // 1. DÉCLARATION DE LA DÉPENDANCE
    // ========================================

    private final BCryptPasswordEncoder passwordEncoder;

    // ========================================
    // 2. INJECTION DE LA DÉPENDANCE
    // ========================================

    public BCryptPasswordHasher(
            BCryptPasswordEncoder passwordEncoder
    ) {
        this.passwordEncoder = passwordEncoder;
    }

    // ========================================
    // 3. HACHER UN MOT DE PASSE
    // ========================================

    @Override
    public String hash(String rawPassword) {

        return passwordEncoder.encode(rawPassword);
    }

    // ========================================
    // 4. VÉRIFIER UN MOT DE PASSE
    // ========================================

    @Override
    public boolean matches(
            String rawPassword,
            String hashedPassword
    ) {

        return passwordEncoder.matches(
                rawPassword,
                hashedPassword
        );
    }
}