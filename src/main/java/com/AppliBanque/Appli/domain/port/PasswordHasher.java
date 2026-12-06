package com.AppliBanque.Appli.domain.port;

public interface PasswordHasher {

    // Hacher le mot de passe avant son enregistrement.
    String hash(String rawPassword);

    // Vérifier la correspondance entre le mot de passe
    // saisi et le mot de passe haché.
    boolean matches(
            String rawPassword,
            String hashedPassword
    );
}