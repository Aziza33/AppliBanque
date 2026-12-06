package com.AppliBanque.Appli.infrastructure.driving.rest.dto;

import com.AppliBanque.Appli.domain.model.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

// DTO représentant un compte bancaire retourné par l'API REST
@Schema(description = "Informations d'un compte bancaire")
public record AccountDTO(

        // Identifiant unique du compte bancaire
        @Schema(
                description = "Identifiant unique du compte bancaire",
                example = "01ARZ3NDEKTSV4RRFFQ69G5FAV"
        )
        String id,

        // Identifiant du client propriétaire
        @Schema(
                description = "Identifiant du client propriétaire",
                example = "01ARZ3NDEKTSV4RRFFQ69G5FAW"
        )
        String clientId,

        // Solde du compte bancaire
        @Schema(
                description = "Solde du compte bancaire",
                example = "0.00"
        )
        BigDecimal balance,

        // Type du compte bancaire
        @Schema(
                description = "Type du compte bancaire",
                example = "CURRENT"
        )
        AccountType type,

        // Nom du compte bancaire
        @Schema(
                description = "Nom du compte bancaire",
                example = "Mon compte courant"
        )
        String name

) {
}