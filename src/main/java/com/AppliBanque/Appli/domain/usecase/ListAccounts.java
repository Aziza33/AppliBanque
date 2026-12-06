package com.AppliBanque.Appli.domain.usecase;

import com.AppliBanque.Appli.domain.model.Account;
import com.AppliBanque.Appli.domain.port.AccountRepository;
import com.AppliBanque.Appli.domain.port.ClientRepository;
import com.AppliBanque.Appli.domain.exception.ClientNotFoundException;

import java.util.List;

// Use case permettant de lister les comptes d'un client
public class ListAccounts {

    // ==========================================
    // 1. DÉCLARATION DES DÉPENDANCES
    // ==========================================

    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;


    // ==========================================
    // 2. INJECTION DES DÉPENDANCES
    // ==========================================

    public ListAccounts(
            AccountRepository accountRepository,
            ClientRepository clientRepository) {

        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
    }


    // ==========================================
    // 3. RÉCUPÉRATION DES COMPTES DU CLIENT
    // ==========================================

    public List<Account> execute(String clientId) {

        // Vérifier que le client existe
        if (!clientRepository.existsById(clientId)) {
            throw new ClientNotFoundException(clientId);
        }

        // Récupérer tous les comptes associés au client
        return accountRepository.findByClientId(clientId);
    }
}