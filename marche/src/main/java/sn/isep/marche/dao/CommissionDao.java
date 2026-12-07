package sn.isep.marche.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import sn.isep.marche.modele.LigneVente;

public interface CommissionDao {
    /** Le taux propre à la boutique de l'offre (peut être null) et la catégorie de son produit. */
    record InfoTaux(BigDecimal tauxVendeur, long categorieId) { }

    Optional<InfoTaux> infoTaux(Connection c, long offreId) throws SQLException;

    void definirTauxBoutique(Connection c, long boutiqueId, BigDecimal taux) throws SQLException;

    void definirTauxCategorie(Connection c, long categorieId, BigDecimal taux) throws SQLException;

    /**
     * Lignes des commandes payées (paiement REUSSI) sur la période [debut, finExclue[,
     * hors sous-commandes annulées. boutiqueId null = toutes les boutiques.
     */
    List<LigneVente> lignesPayees(Connection c, Long boutiqueId, LocalDateTime debut, LocalDateTime finExclue)
            throws SQLException;
}
