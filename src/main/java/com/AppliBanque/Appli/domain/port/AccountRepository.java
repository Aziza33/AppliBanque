package com.AppliBanque.Appli.domain.port;

import com.AppliBanque.Appli.domain.model.Account;

import java.util.List;

// Port définissant les opérations de persistance des comptes bancaires
public interface AccountRepository {

    // Enregistrer un compte bancaire
    Account save(Account account);

    // Récupérer tous les comptes bancaires d'un client via son ID
    List<Account> findByClientId(String clientId);

}