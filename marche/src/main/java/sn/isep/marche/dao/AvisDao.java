package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import sn.isep.marche.modele.StatutSousCommande;

public interface AvisDao {
    /** L'acheteur d'une ligne de commande et l'état de livraison de sa sous-commande. */
    record InfoLigne(long clientId, StatutSousCommande statutSousCommande) { }

    Optional<InfoLigne> infoLigne(Connection c, long ligneCommandeId) throws SQLException;

    /** Lève SQLIntegrityConstraintViolationException si la ligne a déjà un avis (colonne UNIQUE). */
    long creer(Connection c, long ligneCommandeId, int note, String commentaire) throws SQLException;
}
