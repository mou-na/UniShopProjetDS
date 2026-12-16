package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import tn.unishop.repository.ProduitRepository;
import tn.unishop.repository.JdbcProduitRepository;
import tn.unishop.repository.CommandeRepository;
import tn.unishop.repository.JdbcCommandeRepository;

import tn.unishop.service.ProduitService;
import tn.unishop.service.CommandeService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/commande")
public class CommandeServlet extends HttpServlet {

    private final CommandeService commandeService = new CommandeService( new JdbcProduitRepository(), new JdbcCommandeRepository());
    private final ProduitService produitService = new ProduitService(new JdbcProduitRepository());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            var produit = produitService.trouverParId(id);
            if (produit.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit introuvable.");
                return;
            }
            request.setAttribute("produit", produit.get());
            request.getRequestDispatcher("/WEB-INF/views/commande.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");

        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());

        } catch (SQLException e) {
            throw new ServletException("Impossible d'ouvrir le formulaire de commande.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String nom = request.getParameter("nom");
        String email = request.getParameter("email");
        try {
            int produitId = Integer.parseInt(request.getParameter("produitId"));
            int quantite = Integer.parseInt(request.getParameter("quantite"));
            int commandeId = commandeService.enregistrer(nom, email, produitId, quantite);

            request.setAttribute("commandeId", commandeId);
            request.setAttribute("nomClient", nom.trim());
            request.getRequestDispatcher("/WEB-INF/views/confirmation.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant ou quantité invalide.");
        } catch (IllegalArgumentException | SQLException e) {
            try {
                int produitId = Integer.parseInt(request.getParameter("produitId"));
                if (produitId <= 0) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");
                    return;
                }

                var produit = produitService.trouverParId(produitId);
                if (produit.isEmpty()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit introuvable.");
                    return;
                }

                request.setAttribute("erreur", e.getMessage());
                request.setAttribute("produit", produit.get());
                request.getRequestDispatcher("/WEB-INF/views/commande.jsp").forward(request, response);
            } catch (SQLException nested) {
                throw new ServletException("Impossible de traiter la commande.", nested);
            }
        }
    }
}
