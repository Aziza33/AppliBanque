package com.AppliBanque.Appli.domain.port;

import com.AppliBanque.Appli.domain.model.Client;
import java.util.*;

public interface ClientRepository {

    // Enregistrer un nouveau client
    Client save(Client client);

    // Récupérer la liste de tous les clients
    List<Client> findAll();

    // Vérifier si un client existe à partir de son prénom et de son nom
    boolean existsBy(String firstName, String lastName);

    // Vérifier si un client existe à partir de son identifiant
    boolean existsById(String id);

    // Récupérer un client à partir de son identifiant
    Optional<Client> findById(String id);
}