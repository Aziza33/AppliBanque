package com.AppliBanque.Appli.infrastructure.driven.jpa;

import com.AppliBanque.Appli.domain.model.Account;
import com.AppliBanque.Appli.domain.port.AccountRepository;

import org.springframework.stereotype.Repository;

import java.util.List;

// Adaptateur permettant au domaine de communiquer avec JPA
@Repository
public class JpaAccountRepository implements AccountRepository {


    // ========================================
    // 1. DÉCLARATION DE LA DÉPENDANCE
    // ========================================

    private final JpaAccountSpringRepository springRepository;


    // ========================================
    // 2. INJECTION DE LA DÉPENDANCE
    // ========================================

    // Spring injecte automatiquement le repository JPA
    public JpaAccountRepository(
            JpaAccountSpringRepository springRepository) {

        this.springRepository = springRepository;
    }


    // ========================================
    // 3. ENREGISTRER UN COMPTE BANCAIRE
    // ========================================

    @Override
    public Account save(Account account) {

        // Transformer l'objet métier Account en entité JPA
        AccountEntity entity = toEntity(account);

        // Enregistrer l'entité dans PostgreSQL
        AccountEntity savedEntity = springRepository.save(entity);

        // Transformer l'entité enregistrée en objet métier
        return toDomain(savedEntity);
    }


    // ========================================
    // 4. LISTER LES COMPTES D'UN CLIENT
    // ========================================

    @Override
    public List<Account> findByClientId(String clientId) {

        // Récupérer les entités JPA associées au client
        return springRepository.findByClientId(clientId)

                // Parcourir la liste des entités
                .stream()

                // Transformer chaque entité en objet métier Account
                .map(this::toDomain)

                // Retourner une liste de comptes bancaires
                .toList();
    }


    // ========================================
    // 5. MAPPING : DOMAINE VERS ENTITÉ JPA
    // ========================================

    private AccountEntity toEntity(Account account) {

        return new AccountEntity(
                account.id(),
                account.clientId(),
                account.balance(),
                account.type(),
                account.name()
        );
    }


    // ========================================
    // 6. MAPPING : ENTITÉ JPA VERS DOMAINE
    // ========================================

    private Account toDomain(AccountEntity entity) {

        return new Account(
                entity.getId(),
                entity.getClientId(),
                entity.getBalance(),
                entity.getType(),
                entity.getName()
        );
    }
}