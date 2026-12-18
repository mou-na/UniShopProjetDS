package com.unishop.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.unishop.model.Produit;
import com.unishop.repository.ProduitRepository;

@Service
public class ProduitService {

	private final ProduitRepository produitRepository;

	public ProduitService(ProduitRepository produitRepository) {
		this.produitRepository = produitRepository;
	}

	public List<Produit> lister() throws SQLException {
		return produitRepository.lister();
	}

	public List<Produit> rechercher(String terme) throws SQLException {
		if (terme == null) {
			terme = "";
		}
		return produitRepository.rechercher(terme.trim());
	}

	public Optional<Produit> trouverParId(int id) throws SQLException {
		if (id <= 0) {
			throw new IllegalArgumentException("Identifiant invalide.");
		}
		return produitRepository.trouverParId(id);
	}

	public boolean diminuerStock(int produitId, int quantite) throws SQLException {

		if (produitId <= 0) {
			throw new IllegalArgumentException("Identifiant du produit invalide.");
		}

		if (quantite <= 0) {
			throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
		}

		Optional<Produit> produit = produitRepository.trouverParId(produitId);

		if (produit.isEmpty()) {
			throw new IllegalArgumentException("Produit introuvable.");
		}

		if (produit.get().getStock() < quantite) {
			throw new IllegalArgumentException("Stock insuffisant pour la quantité demandée.");
		}

		return produitRepository.diminuerStock(produitId, quantite);
	}
}
