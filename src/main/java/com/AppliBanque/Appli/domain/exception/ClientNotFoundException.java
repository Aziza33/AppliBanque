package com.AppliBanque.Appli.domain.exception;

// Exception métier déclenchée lorsqu'un client n'existe pas
public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(String clientId) {

        super("Aucun client trouvé avec l'identifiant : " + clientId);
    }
}