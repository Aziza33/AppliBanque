package com.AppliBanque.Appli.infrastructure.driving.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Le login est obligatoire")
        @Size(min = 3, max = 100,
                message = "Le login doit contenir entre 3 et 100 caractères")
        String login,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 72,
                message = "Le mot de passe doit contenir entre 8 et 72 caractères")
        String password,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(min = 2, max = 50,
                message = "Le prénom doit contenir entre 2 et 50 caractères")
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(min = 2, max = 50,
                message = "Le nom doit contenir entre 2 et 50 caractères")
        String lastName

) {

    // Ne jamais afficher le mot de passe dans les logs
    @Override
    public String toString() {
        return "RegisterRequest[login=" + login + "]";
    }
}