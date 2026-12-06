package com.AppliBanque.Appli.infrastructure.application.config;

import com.AppliBanque.Appli.domain.port.ClientRepository;
import com.AppliBanque.Appli.domain.port.AccountRepository;
import com.AppliBanque.Appli.domain.port.UserRepository;
import com.AppliBanque.Appli.domain.port.PasswordHasher;
import com.AppliBanque.Appli.domain.port.StockRepository;

import com.AppliBanque.Appli.domain.usecase.CreateClient;
import com.AppliBanque.Appli.domain.usecase.ListClients;
import com.AppliBanque.Appli.domain.usecase.GetClient;
import com.AppliBanque.Appli.domain.usecase.CreateAccount;
import com.AppliBanque.Appli.domain.usecase.ListAccounts;
import com.AppliBanque.Appli.domain.usecase.CreateUser;
import com.AppliBanque.Appli.domain.usecase.FindUser;
import com.AppliBanque.Appli.domain.usecase.ListStocks;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class UseCaseConfiguration {

    // ========================================
    // 1. CRÉATION D'UN CLIENT
    // ========================================

    @Bean
    public CreateClient createClient(
            ClientRepository clientRepository
    ) {

        return new CreateClient(clientRepository);
    }

    // ========================================
    // 2. LISTE DES CLIENTS
    // ========================================

    @Bean
    public ListClients listClients(
            ClientRepository clientRepository
    ) {

        return new ListClients(clientRepository);
    }

    // ========================================
    // 3. CRÉATION D'UN COMPTE BANCAIRE
    // ========================================

    @Bean
    public CreateAccount createAccount(
            AccountRepository accountRepository,
            ClientRepository clientRepository
    ) {

        return new CreateAccount(
                accountRepository,
                clientRepository
        );
    }

    // ========================================
    // 4. LISTE DES COMPTES BANCAIRES
    // ========================================

    @Bean
    public ListAccounts listAccounts(
            AccountRepository accountRepository,
            ClientRepository clientRepository
    ) {

        return new ListAccounts(
                accountRepository,
                clientRepository
        );
    }

    // ========================================
    // 5. RECHERCHE D'UN CLIENT
    // ========================================

    @Bean
    public GetClient getClient(
            ClientRepository clientRepository
    ) {

        return new GetClient(clientRepository);
    }

    // ========================================
    // 6. CRÉATION D'UN UTILISATEUR - TP6
    // ========================================

    @Bean
    public CreateUser createUser(
            UserRepository userRepository,
            CreateClient createClient,
            PasswordHasher passwordHasher
    ) {

        return new CreateUser(
                userRepository,
                createClient,
                passwordHasher
        );
    }

    // ========================================
    // 7. RECHERCHE D'UN UTILISATEUR - TP6
    // ========================================

    @Bean
    public FindUser findUser(
            UserRepository userRepository
    ) {

        return new FindUser(userRepository);
    }

    // ========================================
    // 8. HACHAGE DES MOTS DE PASSE - TP6
    // ========================================

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    // ========================================
    // 9. LISTE DES COURS DE BOURSE - ÉVALUATION
    // ========================================

    @Bean
    public ListStocks listStocks(
            StockRepository stockRepository
    ) {

        return new ListStocks(stockRepository);
    }
}