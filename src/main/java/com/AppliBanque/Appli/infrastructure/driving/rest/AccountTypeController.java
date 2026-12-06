package com.AppliBanque.Appli.infrastructure.driving.rest;

import com.AppliBanque.Appli.domain.model.AccountType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.jspecify.annotations.NullMarked;

import java.util.Arrays;
import java.util.List;

// Contrôleur REST permettant de consulter
// les types de comptes et leurs noms autorisés.
@Tag(
        name = "Types de comptes bancaires",
        description = "Consultation des types et noms de comptes autorisés"
)

// Indiquer à Swagger que le JWT est nécessaire
@SecurityRequirement(name = "bearerAuth")

@RestController
@RequestMapping("/api/account-types")
@NullMarked
public class AccountTypeController {

    // ========================================
    // 1. DTO DES TYPES DE COMPTES
    // ========================================

    public record AccountTypeDTO(
            String type,
            String label,
            List<String> allowedNames
    ) {
    }

    // ========================================
    // 2. LISTER LES TYPES DE COMPTES
    // ========================================

    @Operation(
            summary = "Lister les types de comptes bancaires",
            description = "Retourne les types de comptes et leurs noms autorisés"
    )

    @ApiResponse(
            responseCode = "200",
            description = "Liste des types de comptes récupérée"
    )

    @ApiResponse(
            responseCode = "401",
            description = "Authentification requise"
    )

    @GetMapping
    public List<AccountTypeDTO> list() {

        // Récupérer toutes les valeurs de l'enum AccountType
        return Arrays.stream(AccountType.values())

                // Transformer chaque type de compte en DTO
                .map(type -> new AccountTypeDTO(
                        type.name(),
                        type.getLabel(),
                        type.getAllowedNames()
                ))

                // Transformer le résultat en liste
                .toList();
    }
}