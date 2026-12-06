package com.AppliBanque.Appli.domain.usecase;

import com.AppliBanque.Appli.domain.model.User;
import com.AppliBanque.Appli.domain.port.UserRepository;
import com.AppliBanque.Appli.domain.exception.UserNotFoundException;

import java.util.Locale;

public class FindUser {

    // ========================================
    // 1. DÉCLARATION DE LA DÉPENDANCE
    // ========================================

    private final UserRepository userRepository;

    // ========================================
    // 2. INJECTION DE LA DÉPENDANCE
    // ========================================

    public FindUser(UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    // ========================================
    // 3. RECHERCHER UN UTILISATEUR PAR LOGIN
    // ========================================

    public User execute(String login) {

        if (login == null || login.isBlank()) {

            throw new IllegalArgumentException(
                    "Le login est obligatoire"
            );
        }

        String normalizedLogin = login.trim()
                .toLowerCase(Locale.ROOT);

        return userRepository.findByLogin(normalizedLogin)
                .orElseThrow(UserNotFoundException::new);
    }
}