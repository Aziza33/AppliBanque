package com.AppliBanque.Appli.domain.port;

import com.AppliBanque.Appli.domain.model.Stock;

import java.util.List;

// Port sortant permettant de récupérer les actions boursières
public interface StockRepository {

    // Récupérer toutes les actions
    List<Stock> findAll();
}