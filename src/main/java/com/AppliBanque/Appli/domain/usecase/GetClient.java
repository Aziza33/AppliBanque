package com.AppliBanque.Appli.domain.usecase;

import com.AppliBanque.Appli.domain.model.Client;
import com.AppliBanque.Appli.domain.port.ClientRepository;
import com.AppliBanque.Appli.domain.exception.ClientNotFoundException;

// Use case permettant de récupérer un client
// à partir de son identifiant unique.
public class GetClient {

    // ========================================
    // 1. DÉCLARATION DE LA DÉPENDANCE
    // ========================================

    // Repository permettant d'accéder aux clients.
    private final ClientRepository clientRepository;


    // ========================================
    // 2. INJECTION DE LA DÉPENDANCE
    // ========================================

    public GetClient(ClientRepository clientRepository) {

        this.clientRepository = clientRepository;
    }


    // ========================================
    // 3. RÉCUPÉRER UN CLIENT PAR SON ID
    // ========================================

    public Client execute(String id) {

        // Rechercher le client à partir de son identifiant.
        // Si le client existe, retourner ses informations.
        // Sinon, déclencher une exception métier.

        return clientRepository.findById(id)
                .orElseThrow(
                        () -> new ClientNotFoundException(id)
                );
    }
}