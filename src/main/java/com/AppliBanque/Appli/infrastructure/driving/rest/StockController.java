package com.AppliBanque.Appli.infrastructure.driving.rest;

import com.AppliBanque.Appli.domain.model.Stock;
import com.AppliBanque.Appli.domain.usecase.ListStocks;

import com.AppliBanque.Appli.infrastructure.driving.rest.dto.StockDTO;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

// Documentation Swagger
@Tag(
        name = "Cours de bourse",
        description = "Consultation des cours de bourse fictifs"
)

// Indiquer à Swagger que cette API nécessite un JWT
@SecurityRequirement(name = "bearerAuth")

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    // ========================================
    // 1. DÉCLARATION DE LA DÉPENDANCE
    // ========================================

    private final ListStocks listStocks;


    // ========================================
    // 2. INJECTION DE LA DÉPENDANCE
    // ========================================

    public StockController(ListStocks listStocks) {

        this.listStocks = listStocks;
    }


    // ========================================
    // 3. LISTER LES COURS DE BOURSE : GET
    // ========================================

    @Operation(summary = "Consulter les cours de bourse")
    @ApiResponse(responseCode = "200",
            description = "Liste des cours de bourse")
    @ApiResponse(responseCode = "401",
            description = "Authentification requise")
    @ApiResponse(responseCode = "403",
            description = "Accès interdit")

    @GetMapping
    public List<StockDTO> list() {

        // Exécuter le use case
        return listStocks.execute()

                // Parcourir les objets métier
                .stream()

                // Transformer chaque Stock en StockDTO
                .map(this::toDTO)

                // Retourner la liste au format JSON
                .toList();
    }


    // ========================================
    // 4. MAPPING : STOCK VERS STOCKDTO
    // ========================================

    private StockDTO toDTO(Stock stock) {

        return new StockDTO(
                stock.id(),
                stock.symbol(),
                stock.name(),
                stock.price(),
                stock.variation()
        );
    }
}