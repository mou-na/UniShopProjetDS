package com.unishop.dto;

import java.math.BigDecimal;

public record ProduitDTO(int id, String nom, String description, BigDecimal prix, String categorie, int stock) {
}
