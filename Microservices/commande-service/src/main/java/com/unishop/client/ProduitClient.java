package com.unishop.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.unishop.dto.ProduitDTO;

@Component
public class ProduitClient {

	private final RestClient restClient;

	public ProduitClient() {
		this.restClient = RestClient.builder().baseUrl("http://localhost:8081").build();
	}

	public ProduitDTO trouverParId(int id) {

		return restClient.get().uri("/api/produits/{id}", id).retrieve().body(ProduitDTO.class);
	}

	public boolean diminuerStock(int produitId, int quantite) {

		return restClient.put().uri("/api/produits/{id}/stock?quantite={quantite}", produitId, quantite)
				.exchange((request, response) -> response.getStatusCode().is2xxSuccessful());
	}
}