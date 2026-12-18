package com.unishop.service;

import java.math.BigDecimal;
import java.sql.SQLException;

import org.springframework.stereotype.Service;

import com.unishop.client.ProduitClient;
import com.unishop.dto.ProduitDTO;
import com.unishop.repository.CommandeRepository;

@Service
public class CommandeService {

	private final ProduitClient produitClient;
	private final CommandeRepository commandeRepository;

	public CommandeService(ProduitClient produitClient, CommandeRepository commandeRepository) {
		this.produitClient = produitClient;
		this.commandeRepository = commandeRepository;
	}

	public int enregistrer(String nom, String email, int produitId, int quantite) throws SQLException {

		if (nom == null || nom.isBlank()) {
			throw new IllegalArgumentException("Veuillez saisir un nom valide.");
		}

		if (email == null || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
			throw new IllegalArgumentException("Veuillez saisir une adresse e-mail valide.");
		}

		if (quantite < 1) {
			throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
		}

		ProduitDTO produit = produitClient.trouverParId(produitId);

		boolean stockMisAJour = produitClient.diminuerStock(produitId, quantite);

		if (!stockMisAJour) {
			throw new IllegalArgumentException("Produit introuvable ou stock insuffisant.");
		}

		BigDecimal prixUnitaire = produit.prix();
		BigDecimal montantTotal = prixUnitaire.multiply(BigDecimal.valueOf(quantite));

		return commandeRepository.enregistrer(nom.trim(), email.trim(), produitId, quantite, prixUnitaire,
				montantTotal);
	}
}