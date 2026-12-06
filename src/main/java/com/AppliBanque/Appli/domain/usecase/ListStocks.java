package com.AppliBanque.Appli.domain.usecase;

import com.AppliBanque.Appli.domain.model.Stock;
import com.AppliBanque.Appli.domain.port.StockRepository;

import java.util.List;

// Use case permettant de consulter les cours de bourse
public class ListStocks {

    private final StockRepository stockRepository;

    // Injection de dépendance par constructeur
    public ListStocks(StockRepository stockRepository) {

        this.stockRepository = stockRepository;
    }

    // Exécution du cas d'utilisation
    public List<Stock> execute() {

        return stockRepository.findAll();
    }
}