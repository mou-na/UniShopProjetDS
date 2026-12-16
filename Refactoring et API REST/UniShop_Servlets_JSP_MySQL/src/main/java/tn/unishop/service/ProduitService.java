package tn.unishop.service;

import tn.unishop.model.Produit;
import tn.unishop.repository.ProduitRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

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
}
