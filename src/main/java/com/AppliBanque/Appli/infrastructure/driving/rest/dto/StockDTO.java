package com.AppliBanque.Appli.infrastructure.driving.rest.dto;

import java.math.BigDecimal;

// DTO permettant de transmettre les cours de bourse
// au format JSON sans exposer les entités JPA
public record StockDTO(

        String id,
        String symbol,
        String name,
        BigDecimal price,
        BigDecimal variation

) {
}