package com.AppliBanque.Appli.domain.usecase;

// Interface permettant d'accéder aux données des clients.
// Le use case dépend d'une abstraction et non de JDBC.
import com.AppliBanque.Appli.domain.port.ClientRepository;

// Modèle métier représentant un client de la banque.
import com.AppliBanque.Appli.domain.model.Client;

// Bibliothèque permettant de générer un identifiant unique ULID.
import com.github.f4b6a3.ulid.UlidCreator;

// Exception métier déclenchée lorsqu'un client existe déjà.
import com.AppliBanque.Appli.domain.exception.ClientAlreadyExistsException;


// Use case responsable de la création d'un client.
// Cette classe contient les règles métier liées à cette création.
// Elle reste indépendante de Spring et de PostgreSQL.
public class CreateClient {

    // ========================================
    // 1. DÉCLARATION DE LA DÉPENDANCE
    // ========================================

    // Repository permettant de vérifier l'existence
    // d'un client et de l'enregistrer.
    // final signifie que cette référence ne pourra
    // plus être modifiée après son initialisation.
    private final ClientRepository clientRepository;


    // ========================================
    // 2. INJECTION DE LA DÉPENDANCE
    // ========================================

    // Le repository est transmis au use case
    // lors de la création de l'objet CreateClient.
    // Cette injection est réalisée par notre
    // classe UseCaseConfiguration.
    public CreateClient(ClientRepository clientRepository) {

        this.clientRepository = clientRepository;
    }


    // ========================================
    // 3. CRÉATION D'UN CLIENT : execute()
    // ========================================

    // Cette méthode reçoit le prénom et le nom du client.
    // Elle applique les règles métier avant de l'enregistrer.
    // Elle retourne ensuite le client créé.
    public Client execute(String firstName, String lastName) {


        // ----------------------------------------
        // 3.1. Validation des champs
        // ----------------------------------------

        // Vérifier que le prénom est renseigné.
        // null signifie qu'aucune valeur n'a été transmise.
        // isBlank() vérifie si la chaîne est vide
        // ou contient uniquement des espaces.
        if (firstName == null || firstName.isBlank()) {

            // Interrompre la création si le prénom est invalide.
            throw new IllegalArgumentException(
                    "Le prénom est obligatoire"
            );
        }

        // Vérifier que le nom est renseigné.
        if (lastName == null || lastName.isBlank()) {

            // Interrompre la création si le nom est invalide.
            throw new IllegalArgumentException(
                    "Le nom est obligatoire"
            );
        }


        // ----------------------------------------
        // 3.2. Vérification des doublons
        // ----------------------------------------

        // Interroger le repository pour vérifier
        // si un client possède déjà ce prénom et ce nom.
        // existsBy() retourne true si le client existe,
        // false dans le cas contraire.
        if (clientRepository.existsBy(firstName, lastName)) {

            // Déclencher une exception métier
            // pour empêcher la création d'un doublon.
            throw new ClientAlreadyExistsException(
                    "Ce client existe déjà"
            );
        }


        // ----------------------------------------
        // 3.3. Génération d'un identifiant ULID
        // ----------------------------------------

        // Générer un identifiant unique de 26 caractères.
        // L'ULID contient une composante temporelle
        // permettant notamment un tri chronologique.
        // toString() convertit l'ULID en chaîne de caractères.
        String id = UlidCreator.getUlid().toString();


        // ----------------------------------------
        // 3.4. Création de l'entité Client
        // ----------------------------------------

        // Instancier notre modèle métier Client
        // avec les trois informations nécessaires :
        // identifiant, prénom et nom.
        Client client = new Client(
                id,
                firstName,
                lastName
        );


        // ----------------------------------------
        // 3.5. Enregistrement du client
        // ----------------------------------------

        // Demander au repository d'enregistrer le client.
        // Le use case ne connaît pas la technologie
        // utilisée pour stocker les données.
        // Dans notre application, JdbcClientRepository
        // exécute la requête INSERT dans PostgreSQL.

        // Retourner le client enregistré.
        return clientRepository.save(client);
    }
}