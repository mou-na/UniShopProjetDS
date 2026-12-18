package com.unishop.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unishop.dto.ProduitDTO;
import com.unishop.service.ProduitService;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

	private final ProduitService produitService;

	public ProduitController(ProduitService produitService) {
		this.produitService = produitService;
	}

	@GetMapping
	public ResponseEntity<List<ProduitDTO>> lister() throws SQLException {

		List<ProduitDTO> produits = produitService.lister().stream().map(p -> new ProduitDTO(p.getId(), p.getNom(),
				p.getDescription(), p.getPrix(), p.getCategorie(), p.getStock())).toList();

		return ResponseEntity.ok(produits);
	}

	@GetMapping("/recherche")
	public ResponseEntity<List<ProduitDTO>> rechercher(@RequestParam(required = false) String q) throws SQLException {

		List<ProduitDTO> produits = produitService.rechercher(q).stream().map(p -> new ProduitDTO(p.getId(), p.getNom(),
				p.getDescription(), p.getPrix(), p.getCategorie(), p.getStock())).toList();

		return ResponseEntity.ok(produits);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ProduitDTO> trouverParId(@PathVariable int id) throws SQLException {

		return produitService
				.trouverParId(id).map(p -> new ProduitDTO(p.getId(), p.getNom(), p.getDescription(), p.getPrix(),
						p.getCategorie(), p.getStock()))
				.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@PutMapping("/{id}/stock")
	public ResponseEntity<String> diminuerStock(@PathVariable int id, @RequestParam int quantite) throws SQLException {

		boolean updated = produitService.diminuerStock(id, quantite);

		if (!updated) {
			return ResponseEntity.badRequest().body("Produit introuvable ou stock insuffisant.");
		}

		return ResponseEntity.ok("Stock mis à jour avec succès.");
	}
}
