package com.AppliBanque.Appli.infrastructure.driven.jpa;

import com.AppliBanque.Appli.domain.model.Stock;
import com.AppliBanque.Appli.domain.port.StockRepository;

import org.springframework.stereotype.Repository;

import java.util.List;

// Adaptateur permettant au domaine de communiquer avec JPA
@Repository
public class JpaStockRepository implements StockRepository {


    // ========================================
    // 1. DÉCLARATION DE LA DÉPENDANCE
    // ========================================

    private final JpaStockSpringRepository springRepository;


    // ========================================
    // 2. INJECTION DE LA DÉPENDANCE
    // ========================================

    public JpaStockRepository(
            JpaStockSpringRepository springRepository) {

        this.springRepository = springRepository;
    }


    // ========================================
    // 3. LISTER LES ACTIONS BOURSIÈRES
    // ========================================

    @Override
    public List<Stock> findAll() {

        // Récupérer toutes les actions depuis PostgreSQL
        return springRepository.findAll()

                // Parcourir les entités JPA
                .stream()

                // Transformer chaque entité en objet métier
                .map(this::toDomain)

                // Retourner la liste des actions
                .toList();
    }


    // ========================================
    // 4. MAPPING : ENTITÉ JPA VERS DOMAINE
    // ========================================

    private Stock toDomain(StockEntity entity) {

        return new Stock(
                entity.getId(),
                entity.getSymbol(),
                entity.getName(),
                entity.getPrice(),
                entity.getVariation()
        );
    }
}