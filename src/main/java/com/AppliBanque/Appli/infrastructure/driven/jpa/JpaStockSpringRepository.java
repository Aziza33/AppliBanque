package com.AppliBanque.Appli.infrastructure.driven.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import org.jspecify.annotations.NonNull;

// Repository Spring Data JPA permettant
// de communiquer avec la table stocks
public interface JpaStockSpringRepository
        extends JpaRepository<@NonNull StockEntity, @NonNull String> {

}