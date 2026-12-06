package com.AppliBanque.Appli.infrastructure.driving.rest;

import com.AppliBanque.Appli.domain.model.Account;
import com.AppliBanque.Appli.domain.usecase.CreateAccount;
import com.AppliBanque.Appli.domain.usecase.ListAccounts;

import com.AppliBanque.Appli.infrastructure.driving.rest.dto.AccountDTO;
import com.AppliBanque.Appli.infrastructure.driving.rest.dto.CreateAccountRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.util.List;


// Documentation Swagger
@Tag(
        name = "Gestion des comptes bancaires",
        description = "Création et consultation des comptes d'un client"
)

// Indique que cette classe est un contrôleur REST
@RestController

// URL commune à toutes les méthodes du contrôleur
@RequestMapping("/api/clients/{clientId}/accounts")
public class AccountController {


    // ==========================================
    // 1. DÉCLARATION DES DÉPENDANCES
    // ==========================================

    private final CreateAccount createAccount;
    private final ListAccounts listAccounts;


    // ==========================================
    // 2. INJECTION DES DÉPENDANCES
    // ==========================================

    // Spring injecte automatiquement les deux use cases
    public AccountController(
            CreateAccount createAccount,
            ListAccounts listAccounts) {

        this.createAccount = createAccount;
        this.listAccounts = listAccounts;
    }


    // ==========================================
    // 3. CRÉER UN COMPTE BANCAIRE : POST
    // ==========================================

    @Operation(summary = "Créer un compte bancaire")
    @ApiResponse(responseCode = "201", description = "Compte créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Client inexistant")

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDTO create(

            // Récupérer l'identifiant du client dans l'URL
            @PathVariable("clientId") String clientId,

            // Récupérer et valider les données JSON
            @Valid @RequestBody CreateAccountRequest request) {

        // Appeler le use case de création du compte
        Account account = createAccount.execute(
                clientId,
                request.type(),
                request.name()
        );

        // Transformer le compte métier en DTO
        return toDTO(account);
    }


    // ==========================================
    // 4. LISTER LES COMPTES D'UN CLIENT : GET
    // ==========================================

    @Operation(summary = "Lister les comptes bancaires d'un client")
    @ApiResponse(responseCode = "200", description = "Liste des comptes")
    @ApiResponse(responseCode = "404", description = "Client inexistant")

    @GetMapping
    public List<AccountDTO> list(
            @PathVariable("clientId") String clientId) {

        // Récupérer les comptes du client
        return listAccounts.execute(clientId)

                // Parcourir les comptes
                .stream()

                // Transformer chaque compte en DTO
                .map(this::toDTO)

                // Retourner la liste des DTO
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