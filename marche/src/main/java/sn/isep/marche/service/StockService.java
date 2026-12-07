package sn.isep.marche.service;

import sn.isep.marche.dao.StockDAO;
import sn.isep.marche.modele.MouvementStock;

import java.sql.SQLException;
import java.util.List;

public class StockService {

    private final StockDAO stockDAO;

    public StockService() {
        this.stockDAO = new StockDAO();
    }

    // Ajouter du stock
    public void ajouterStock(long offreId, int quantite)
            throws SQLException {

        verifierParametres(offreId, quantite);
        stockDAO.ajouterStock(offreId, quantite);
    }

    // Sortir du stock
    public void sortirStock(long offreId, int quantite)
            throws SQLException {

        verifierParametres(offreId, quantite);
        stockDAO.sortirStock(offreId, quantite);
    }

    // Réserver du stock
    public void reserverStock(long offreId, int quantite)
            throws SQLException {

        verifierParametres(offreId, quantite);
        stockDAO.reserverStock(offreId, quantite);
    }

    // Libérer une réservation
    public void libererStock(long offreId, int quantite)
            throws SQLException {

        verifierParametres(offreId, quantite);
        stockDAO.libererStock(offreId, quantite);
    }

    // Consulter le stock physique
    public int consulterStock(long offreId) throws SQLException {

        verifierOffre(offreId);
        return stockDAO.consulterStock(offreId);
    }

    // Consulter le stock réservé
    public int consulterStockReserve(long offreId)
            throws SQLException {

        verifierOffre(offreId);
        return stockDAO.consulterStockReserve(offreId);
    }

    // Consulter le stock disponible
    public int consulterStockDisponible(long offreId)
            throws SQLException {

        verifierOffre(offreId);
        return stockDAO.consulterStockDisponible(offreId);
    }

    // Consulter l'historique
    public List<MouvementStock> consulterHistorique(long offreId)
            throws SQLException {

        verifierOffre(offreId);
        return stockDAO.historique(offreId);
    }

    private void verifierParametres(long offreId, int quantite) {

        verifierOffre(offreId);

        if (quantite <= 0) {
            throw new IllegalArgumentException(
                    "La quantité doit être supérieure à zéro.");
        }
    }

    private void verifierOffre(long offreId) {

        if (offreId <= 0) {
            throw new IllegalArgumentException("Identifiant d'offre invalide.");
        }
    }
    public boolean estEnAlerte(long offreId) throws SQLException {
    if (offreId <= 0) {
        throw new IllegalArgumentException("Identifiant d'offre invalide.");
    }

    return stockDAO.estEnAlerte(offreId);
}
}
