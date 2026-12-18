package com.unishop.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

@Repository
public class JdbcCommandeRepository implements CommandeRepository {

	private final DataSource dataSource;

	public JdbcCommandeRepository(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	@Override
	public int enregistrer(String nom, String email, int produitId, int quantite, BigDecimal prixUnitaire,
			BigDecimal montantTotal) throws SQLException {

		try (Connection c = dataSource.getConnection()) {

			c.setAutoCommit(false);

			try {
				int clientId;

				try (PreparedStatement ps = c.prepareStatement("INSERT INTO Client(nom,email) VALUES (?,?)",
						Statement.RETURN_GENERATED_KEYS)) {

					ps.setString(1, nom.trim());
					ps.setString(2, email.trim());
					ps.executeUpdate();

					try (ResultSet keys = ps.getGeneratedKeys()) {
						if (!keys.next()) {
							throw new SQLException("ID client non généré.");
						}
						clientId = keys.getInt(1);
					}
				}

				int commandeId;

				try (PreparedStatement ps = c.prepareStatement(
						"INSERT INTO Commande(client_id, montant_total) VALUES (?,?)",
						Statement.RETURN_GENERATED_KEYS)) {

					ps.setInt(1, clientId);
					ps.setBigDecimal(2, montantTotal);
					ps.executeUpdate();

					try (ResultSet keys = ps.getGeneratedKeys()) {
						if (!keys.next()) {
							throw new SQLException("ID commande non généré.");
						}
						commandeId = keys.getInt(1);
					}
				}

				try (PreparedStatement ps = c.prepareStatement(
						"INSERT INTO LigneCommande(commande_id, produit_id, quantite, prix_unitaire) VALUES (?,?,?,?)")) {

					ps.setInt(1, commandeId);
					ps.setInt(2, produitId);
					ps.setInt(3, quantite);
					ps.setBigDecimal(4, prixUnitaire);
					ps.executeUpdate();
				}

				c.commit();

				return commandeId;

			} catch (SQLException | RuntimeException e) {

				try {
					c.rollback();
				} catch (SQLException rollbackError) {
					e.addSuppressed(rollbackError);
				}

				throw e;

			} finally {
				try {
					c.setAutoCommit(true);
				} catch (SQLException ignored) {
				}
			}
		}
	}
}
