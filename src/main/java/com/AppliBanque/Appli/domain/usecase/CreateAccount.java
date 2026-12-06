package com.AppliBanque.Appli.domain.usecase;

import com.AppliBanque.Appli.domain.exception.ClientNotFoundException;
import com.AppliBanque.Appli.domain.model.Account;
import com.AppliBanque.Appli.domain.model.AccountType;
import com.AppliBanque.Appli.domain.port.AccountRepository;
import com.AppliBanque.Appli.domain.port.ClientRepository;
import com.github.f4b6a3.ulid.UlidCreator;

import java.math.BigDecimal;

// Use case permettant de créer un compte bancaire
public class CreateAccount {

    // ========================================
    // 1. DÉCLARATION DES DÉPENDANCES
    // ========================================

    // Repository permettant de gérer les comptes bancaires
    private final AccountRepository accountRepository;

    // Repository permettant de vérifier l'existence du client
    private final ClientRepository clientRepository;

    // ========================================
    // 2. INJECTION DES DÉPENDANCES
    // ========================================

    public CreateAccount(
            AccountRepository accountRepository,
            ClientRepository clientRepository
    ) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
    }

    // ========================================
    // 3. CRÉATION D'UN COMPTE BANCAIRE
    // ========================================

    public Account execute(
            String clientId,
            AccountType type,
            String name
    ) {

        // 1. Vérifier que le client existe dans la base de données
        if (!clientRepository.existsById(clientId)) {
            throw new ClientNotFoundException(clientId);
        }

        // 2. Vérifier que le type de compte est renseigné
        if (type == null) {
            throw new IllegalArgumentException(
                    "Le type de compte est obligatoire."
            );
        }

        // 3. Vérifier que le nom est autorisé pour ce type de compte
        // Les noms autorisés sont définis dans l'enum AccountType.
        if (name == null || !type.isNameAllowed(name)) {
            throw new IllegalArgumentException(
                    "Le nom du compte doit correspondre aux noms autorisés : "
                            + String.join(", ", type.getAllowedNames())
            );
        }

        // 4. Générer un identifiant unique ULID
        String id = UlidCreator.getUlid().toString();

        // 5. Initialiser le solde du compte à zéro
        // BigDecimal permet de manipuler les montants financiers
        // avec précision.
        BigDecimal balance = BigDecimal.ZERO;

        // 6. Créer un nouvel objet Account
        Account account = new Account(
                id,
                clientId,
                balance,
                type,
                name
        );

        // 7. Enregistrer le compte bancaire dans la base de données
        // et retourner le compte enregistré.
        return accountRepository.save(account);
    }
}