package com.unishop.repository;

import java.math.BigDecimal;
import java.sql.SQLException;

public interface CommandeRepository {
	int enregistrer(String nom, String email, int produitId, int quantite, BigDecimal prixUnitaire,
			BigDecimal montantTotal) throws SQLException;
}
