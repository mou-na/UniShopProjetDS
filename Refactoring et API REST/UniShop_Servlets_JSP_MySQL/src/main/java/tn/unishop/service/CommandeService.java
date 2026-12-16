package tn.unishop.service;

import tn.unishop.model.Produit;
import tn.unishop.repository.ProduitRepository;
import tn.unishop.repository.CommandeRepository;

import java.math.BigDecimal;
import java.sql.SQLException;

public class CommandeService {

    private final ProduitRepository produitRepository;
    private final CommandeRepository commandeRepository;

    public CommandeService(ProduitRepository produitRepository, CommandeRepository commandeRepository) {
        this.produitRepository = produitRepository;
        this.commandeRepository = commandeRepository;
    }

    public int enregistrer(String nom, String email, int produitId, int quantite) throws SQLException {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Veuillez saisir un nom valide.");
        }

        if (email == null ||
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Veuillez saisir une adresse e-mail valide.");
        }

        if (quantite < 1) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        }

        Produit produit = produitRepository.trouverParId(produitId).orElseThrow(() -> new IllegalArgumentException("Produit introuvable."));
        if (produit.getStock() < quantite) {
            throw new IllegalArgumentException("Stock insuffisant pour la quantité demandée.");
        }

        BigDecimal prixUnitaire = produit.getPrix();
        BigDecimal montantTotal = prixUnitaire.multiply(BigDecimal.valueOf(quantite));
        return commandeRepository.enregistrer(
                nom.trim(),
                email.trim(),
                produitId,
                quantite,
                prixUnitaire,
                montantTotal
        );
    }
}
