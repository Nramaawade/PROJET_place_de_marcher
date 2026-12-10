package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;

/** Compteurs des tableaux de bord : un COUNT par indicateur, jamais de chargement de listes. */
public interface TableauBordDao {
    /** Sous-commandes payées ou en préparation des boutiques de ce vendeur. */
    int sousCommandesATraiter(Connection c, long vendeurId) throws SQLException;

    /** Offres actives dont le stock disponible (physique - réservé) est au plus égal au seuil d'alerte. */
    int offresSousLeSeuil(Connection c, long vendeurId) throws SQLException;

    int boutiquesParStatut(Connection c, String statut) throws SQLException;
}
