package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import sn.isep.marche.modele.StatutSousCommande;

/** Lecture et mise à jour des statuts de livraison (sous-commandes et commandes). */
public interface LivraisonDao {
    /** vendeurId : propriétaire de la boutique ; clientId : acheteur de la commande. */
    record InfoSousCommande(long id, long commandeId, long boutiqueId, long vendeurId, long clientId,
                            StatutSousCommande statut) { }

    /** Si verrouiller est vrai, la ligne est verrouillée jusqu'à la fin de la transaction (FOR UPDATE). */
    Optional<InfoSousCommande> infoSousCommande(Connection c, long sousCommandeId, boolean verrouiller)
            throws SQLException;

    void changerStatut(Connection c, long sousCommandeId, StatutSousCommande statut) throws SQLException;

    List<StatutSousCommande> statutsDeLaCommande(Connection c, long commandeId) throws SQLException;

    void marquerCommandeLivree(Connection c, long commandeId) throws SQLException;
}

