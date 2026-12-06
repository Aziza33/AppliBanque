package com.AppliBanque.Appli.infrastructure.driving.rest.dto;

import com.AppliBanque.Appli.domain.model.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

// DTO représentant une demande de création de compte bancaire
@Schema(description = "Demande de création d'un compte bancaire")
public record CreateAccountRequest(

        // Le type de compte est obligatoire
        @NotNull(message = "Le type de compte est obligatoire")
        @Schema(
                description = "Type du compte bancaire",
                example = "CURRENT"
        )
        AccountType type,

        // Le nom du compte est obligatoire
        @NotBlank(message = "Le nom du compte est obligatoire")

        // Le nom ne doit pas dépasser 100 caractères
        @Size(
                max = 100,
                message = "Le nom du compte ne doit pas dépasser 100 caractères"
        )
        @Schema(
                description = "Nom du compte bancaire",
                example = "Mon compte courant",
                maxLength = 100
        )
        String name

) {
}