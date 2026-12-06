package com.AppliBanque.Appli.infrastructure.driving.rest;

import com.AppliBanque.Appli.domain.model.Account;
import com.AppliBanque.Appli.domain.usecase.CreateAccount;
import com.AppliBanque.Appli.domain.usecase.ListAccounts;

import com.AppliBanque.Appli.infrastructure.driving.rest.dto.AccountDTO;
import com.AppliBanque.Appli.infrastructure.driving.rest.dto.CreateAccountRequest;
import com.AppliBanque.Appli.infrastructure.driving.security.UserPrincipal;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@Tag(
        name = "Gestion des comptes bancaires",
        description = "Création et consultation des comptes du client authentifié"
)

@SecurityRequirement(name = "bearerAuth")

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    // ==========================================
    // 1. DÉCLARATION DES DÉPENDANCES
    // ==========================================

    private final CreateAccount createAccount;
    private final ListAccounts listAccounts;

    // ==========================================
    // 2. INJECTION DES DÉPENDANCES
    // ==========================================

    public AccountController(
            CreateAccount createAccount,
            ListAccounts listAccounts
    ) {

        this.createAccount = createAccount;
        this.listAccounts = listAccounts;
    }

    // ==========================================
    // 3. CRÉER UN COMPTE BANCAIRE : POST
    // ==========================================

    @Operation(summary = "Créer un compte bancaire")
    @ApiResponse(responseCode = "201", description = "Compte créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "401", description = "Authentification requise")
    @ApiResponse(responseCode = "403", description = "Accès interdit")
    @ApiResponse(responseCode = "404", description = "Client inexistant")

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDTO create(

            // Récupérer l'utilisateur authentifié
            // depuis le contexte Spring Security
            @AuthenticationPrincipal UserPrincipal principal,

            // Récupérer et valider les données JSON
            @Valid @RequestBody CreateAccountRequest request
    ) {

        // Récupérer le clientId issu du JWT vérifié
        String clientId = principal.clientId();

        // Créer un compte pour le client authentifié
        Account account = createAccount.execute(
                clientId,
                request.type(),
                request.name()
        );

        return toDTO(account);
    }

    // ==========================================
    // 4. LISTER LES COMPTES BANCAIRES : GET
    // ==========================================

    @Operation(summary = "Lister mes comptes bancaires")
    @ApiResponse(responseCode = "200", description = "Liste des comptes")
    @ApiResponse(responseCode = "401", description = "Authentification requise")
    @ApiResponse(responseCode = "403", description = "Accès interdit")
    @ApiResponse(responseCode = "404", description = "Client inexistant")

    @GetMapping
    public List<AccountDTO> list(
            @AuthenticationPrincipal UserPrincipal principal
    ) {

        // Récupérer le clientId issu du JWT vérifié
        String clientId = principal.clientId();

        // Retourner uniquement les comptes
        // appartenant au client authentifié
        return listAccounts.execute(clientId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // ==========================================
    // 5. MAPPING : ACCOUNT VERS ACCOUNTDTO
    // ==========================================

    private AccountDTO toDTO(Account account) {

        return new AccountDTO(
                account.id(),
                account.clientId(),
                account.balance(),
                account.type(),
                account.name()
        );
    }
}