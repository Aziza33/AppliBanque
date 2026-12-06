package com.AppliBanque.Appli.infrastructure.application.config;

// On importe notre interface ClientRepository.
// Elle définit comment enregistrer et rechercher les clients.
import com.AppliBanque.Appli.domain.port.ClientRepository;

// On importe le use case qui crée un client.
import com.AppliBanque.Appli.domain.usecase.CreateClient;

// On importe le use case qui liste les clients.
import com.AppliBanque.Appli.domain.usecase.ListClients;

// On importe les annotations Spring.
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// On importe notre interface AccountRepository.
// Elle définit comment enregistrer et rechercher les comptes.
import com.AppliBanque.Appli.domain.port.AccountRepository;

// On importe le use case qui crée un compte bancaire.
import com.AppliBanque.Appli.domain.usecase.CreateAccount;

// On importe le use case qui liste les comptes d'un client.
import com.AppliBanque.Appli.domain.usecase.ListAccounts;

// On importe le use case qui récupère un client
// à partir de son identifiant unique.
import com.AppliBanque.Appli.domain.usecase.GetClient;


// On dit à Spring :
// "Cette classe explique comment fabriquer certains objets."
@Configuration
public class UseCaseConfiguration {


    // ==========================================
    // 1. CONFIGURER LA CRÉATION D'UN CLIENT
    // ==========================================

    // @Bean demande à Spring de créer et gérer cet objet.
    @Bean
    public CreateClient createClient(
            ClientRepository clientRepository
    ) {

        // Spring nous fournit un repository.
        // On le donne à CreateClient pour qu'il
        // puisse enregistrer des clients.

        return new CreateClient(clientRepository);
    }


    // ==========================================
    // 2. CONFIGURER LA LISTE DES CLIENTS
    // ==========================================

    @Bean
    public ListClients listClients(
            ClientRepository clientRepository
    ) {

        // On utilise le même repository
        // pour retrouver les clients enregistrés.

        return new ListClients(clientRepository);
    }


    // ==========================================
    // 3. CONFIGURER LA CRÉATION D'UN COMPTE
    // ==========================================

    // Spring injecte les repositories nécessaires.
    @Bean
    public CreateAccount createAccount(
            AccountRepository accountRepository,
            ClientRepository clientRepository
    ) {

        // AccountRepository permet d'enregistrer le compte.
        // ClientRepository permet de vérifier que le client existe.

        return new CreateAccount(
                accountRepository,
                clientRepository
        );
    }


    // ==========================================
    // 4. CONFIGURER LA LISTE DES COMPTES
    // ==========================================

    // Spring injecte les repositories nécessaires.
    @Bean
    public ListAccounts listAccounts(
            AccountRepository accountRepository,
            ClientRepository clientRepository
    ) {

        // AccountRepository permet de retrouver les comptes.
        // ClientRepository permet de vérifier que le client existe.

        return new ListAccounts(
                accountRepository,
                clientRepository
        );
    }


    // ==========================================
    // 5. CONFIGURER LA RECHERCHE D'UN CLIENT
    // ==========================================

    // @Bean demande à Spring de créer et gérer
    // une instance du use case GetClient.
    @Bean
    public GetClient getClient(
            ClientRepository clientRepository
    ) {

        // Spring recherche une implémentation
        // de l'interface ClientRepository.

        // Dans notre application, cette implémentation
        // est JdbcClientRepository.

        // On transmet le repository au constructeur
        // de GetClient pour lui permettre de rechercher
        // un client à partir de son identifiant ULID.

        // Spring pourra ensuite injecter ce use case
        // dans notre PageController.

        return new GetClient(clientRepository);
    }
}