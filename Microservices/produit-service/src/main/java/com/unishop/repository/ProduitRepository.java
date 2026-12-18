package com.unishop.repository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.unishop.model.Produit;

public interface ProduitRepository {

	List<Produit> lister() throws SQLException;

	List<Produit> rechercher(String terme) throws SQLException;

	Optional<Produit> trouverParId(int id) throws SQLException;

	boolean diminuerStock(int produitId, int quantite) throws SQLException;
}
