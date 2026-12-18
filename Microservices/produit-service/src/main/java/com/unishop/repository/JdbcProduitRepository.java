package com.unishop.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import com.unishop.model.Produit;

@Repository
public class JdbcProduitRepository implements ProduitRepository {

	private static final String SELECT = "SELECT id, nom, description, prix, categorie, stock FROM Produit";

	private final DataSource dataSource;

	public JdbcProduitRepository(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	@Override
	public List<Produit> lister() throws SQLException {
		List<Produit> produits = new ArrayList<>();

		try (Connection c = dataSource.getConnection();
				PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY nom");
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				produits.add(map(rs));
			}
		}

		return produits;
	}

	@Override
	public List<Produit> rechercher(String terme) throws SQLException {
		List<Produit> produits = new ArrayList<>();

		String sql = SELECT + " WHERE nom LIKE ? OR categorie LIKE ? ORDER BY nom";

		try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

			String pattern = "%" + terme.trim() + "%";

			ps.setString(1, pattern);
			ps.setString(2, pattern);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					produits.add(map(rs));
				}
			}
		}

		return produits;
	}

	@Override
	public Optional<Produit> trouverParId(int id) throws SQLException {
		try (Connection c = dataSource.getConnection();
				PreparedStatement ps = c.prepareStatement(SELECT + " WHERE id = ?")) {

			ps.setInt(1, id);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(map(rs)) : Optional.empty();
			}
		}
	}

	@Override
	public boolean diminuerStock(int produitId, int quantite) throws SQLException {

		String sql = "UPDATE Produit SET stock = stock - ? WHERE id = ? AND stock >= ?";

		try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

			ps.setInt(1, quantite);
			ps.setInt(2, produitId);
			ps.setInt(3, quantite);

			return ps.executeUpdate() == 1;
		}
	}

	private Produit map(ResultSet rs) throws SQLException {
		return new Produit(rs.getInt("id"), rs.getString("nom"), rs.getString("description"), rs.getBigDecimal("prix"),
				rs.getString("categorie"), rs.getInt("stock"));
	}
}
