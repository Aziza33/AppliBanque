package com.AppliBanque.Appli.infrastructure.driving.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "Le login est obligatoire")
        @Size(max = 100)
        String login,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(max = 72)
        String password

) {

    // Ne jamais afficher le mot de passe dans les logs
    @Override
    public String toString() {
        return "LoginRequest[login=" + login + "]";
    }
}