package com.AppliBanque.Appli.infrastructure.driving.rest;

import com.AppliBanque.Appli.domain.model.Client;
import com.AppliBanque.Appli.domain.usecase.GetClient;

import com.AppliBanque.Appli.infrastructure.driving.rest.dto.ClientDTO;
import com.AppliBanque.Appli.infrastructure.driving.security.UserPrincipal;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@Tag(
        name = "Gestion des clients",
        description = "Consultation du profil du client authentifié"
)

@SecurityRequirement(name = "bearerAuth")

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    // ========================================
    // 1. DÉCLARATION DE LA DÉPENDANCE
    // ========================================

    private final GetClient getClient;

    // ========================================
    // 2. INJECTION DE LA DÉPENDANCE
    // ========================================

    public ClientController(GetClient getClient) {

        this.getClient = getClient;
    }

    // ========================================
    // 3. RÉCUPÉRER LE CLIENT AUTHENTIFIÉ
    // ========================================

    @Operation(
            summary = "Consulter mon profil",
            description = "Retourne les informations du client authentifié"
    )

    @ApiResponse(responseCode = "200", description = "Profil récupéré")
    @ApiResponse(responseCode = "401", description = "Authentification requise")
    @ApiResponse(responseCode = "404", description = "Client inexistant")

    @GetMapping("/me")
    public ClientDTO getCurrentClient(
            @AuthenticationPrincipal UserPrincipal principal
    ) {

        // Récupérer l'identifiant du client depuis le JWT
        String clientId = principal.clientId();

        // Récupérer le client depuis le domaine
        Client client = getClient.execute(clientId);

        // Transformer le modèle métier en DTO
        return new ClientDTO(
                client.id(),
                client.firstName(),
                client.lastName()
        );
    }
}