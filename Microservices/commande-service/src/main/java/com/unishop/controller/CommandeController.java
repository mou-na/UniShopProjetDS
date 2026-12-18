package com.unishop.controller;

import java.sql.SQLException;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unishop.dto.CommandeDTO;
import com.unishop.service.CommandeService;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

	private final CommandeService commandeService;

	public CommandeController(CommandeService commandeService) {
		this.commandeService = commandeService;
	}

	@PostMapping
	public ResponseEntity<?> enregistrer(@RequestBody CommandeDTO commandeDTO) {

		try {
			int commandeId = commandeService.enregistrer(commandeDTO.nom(), commandeDTO.email(),
					commandeDTO.produitId(), commandeDTO.quantite());

			return ResponseEntity.status(HttpStatus.CREATED)
					.body(Map.of("message", "Commande enregistrée avec succès.", "commandeId", commandeId));

		} catch (IllegalArgumentException e) {

			return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));

		} catch (SQLException e) {

			return ResponseEntity.internalServerError().body(Map.of("erreur", "Impossible d'enregistrer la commande."));
		}
	}
}
