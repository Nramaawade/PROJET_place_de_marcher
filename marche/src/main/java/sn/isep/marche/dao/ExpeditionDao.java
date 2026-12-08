package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import sn.isep.marche.modele.EvenementSuivi;
import sn.isep.marche.modele.Expedition;
import sn.isep.marche.modele.StatutSuivi;

public interface ExpeditionDao {
    long creer(Connection c, Expedition e) throws SQLException;

    Optional<Expedition> trouverParId(Connection c, long id) throws SQLException;

    Optional<Expedition> trouverParSousCommande(Connection c, long sousCommandeId) throws SQLException;

    void ajouterEvenement(Connection c, long expeditionId, StatutSuivi statut, LocalDateTime date)
            throws SQLException;

    /** Historique, du plus ancien au plus récent. */
    List<EvenementSuivi> evenements(Connection c, long expeditionId) throws SQLException;
}
