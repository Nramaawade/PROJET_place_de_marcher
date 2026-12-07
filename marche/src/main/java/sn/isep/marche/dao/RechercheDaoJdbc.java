package sn.isep.marche.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import sn.isep.marche.modele.CritereRecherche;
import sn.isep.marche.modele.ResultatRecherche;
import sn.isep.marche.modele.ResumeProduit;
import sn.isep.marche.modele.Tri;

/**
 * Version de départ, sans optimisation : recherche texte par LIKE, une requête par facette.
 * Elle sert de mesure « avant » pour la campagne de performance (J4).
 * Seules les offres actives d'une boutique VALIDEE sont visibles.
 */
public class RechercheDaoJdbc implements RechercheDao {
    private static final String DEPUIS =
            " FROM produit p"
            + " JOIN offre o ON o.produit_id = p.id AND o.active = TRUE"
            + " JOIN boutique b ON b.id = o.boutique_id AND b.statut = 'VALIDEE'";

    @Override
    public ResultatRecherche rechercher(Connection c, CritereRecherche crit, List<Long> categorieIds,
                                        int limite, int decalage) throws SQLException {
        FiltreSql.Filtre f = FiltreSql.de(crit, categorieIds);

        int total = compter(c, f);
        List<ResumeProduit> produits = lireProduits(c, f, crit.tri(), limite, decalage);

        Map<String, Map<String, Integer>> facettes = new LinkedHashMap<>();
        facette(c, f, "Catégorie", "SELECT c2.nom AS valeur, COUNT(DISTINCT p.id) AS n" + DEPUIS
                + " JOIN categorie c2 ON c2.id = p.categorie_id", " GROUP BY c2.id, c2.nom ORDER BY n DESC, c2.nom",
                facettes);
        facette(c, f, "Marque", "SELECT p.marque AS valeur, COUNT(DISTINCT p.id) AS n" + DEPUIS,
                " AND p.marque IS NOT NULL GROUP BY p.marque ORDER BY n DESC, p.marque", facettes);
        facette(c, f, "Vendeur", "SELECT b.nom AS valeur, COUNT(DISTINCT p.id) AS n" + DEPUIS,
                " GROUP BY b.id, b.nom ORDER BY n DESC, b.nom", facettes);
        facettesAttributs(c, f, facettes);

        return new ResultatRecherche(produits, facettes, total, decalage / Math.max(1, limite), limite);
    }

    private int compter(Connection c, FiltreSql.Filtre f) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(DISTINCT p.id)" + DEPUIS + f.where())) {
            lier(ps, f.params(), 1);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private List<ResumeProduit> lireProduits(Connection c, FiltreSql.Filtre f, Tri tri, int limite, int decalage)
            throws SQLException {
        String sql = "SELECT p.id, p.nom, p.marque, MIN(o.prix) AS prix_min, COUNT(o.id) AS nb_offres,"
                + " (SELECT AVG(av.note) FROM avis av"
                + "  JOIN ligne_commande lc ON lc.id = av.ligne_commande_id"
                + "  JOIN offre o2 ON o2.id = lc.offre_id WHERE o2.produit_id = p.id) AS note_moyenne"
                + DEPUIS + f.where()
                + " GROUP BY p.id, p.nom, p.marque, p.date_creation"
                + " ORDER BY " + ordre(tri) + " LIMIT ? OFFSET ?";
        List<ResumeProduit> resultat = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            int i = lier(ps, f.params(), 1);
            ps.setInt(i++, limite);
            ps.setInt(i, decalage);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal note = rs.getBigDecimal("note_moyenne");
                    resultat.add(new ResumeProduit(rs.getLong("id"), rs.getString("nom"),
                            rs.getString("marque"), rs.getBigDecimal("prix_min"), rs.getInt("nb_offres"),
                            note == null ? null : note.doubleValue()));
                }
            }
        }
        return resultat;
    }

    private void facette(Connection c, FiltreSql.Filtre f, String nom, String debut, String fin,
                         Map<String, Map<String, Integer>> facettes) throws SQLException {
        Map<String, Integer> valeurs = new LinkedHashMap<>();
        try (PreparedStatement ps = c.prepareStatement(debut + f.where() + fin)) {
            lier(ps, f.params(), 1);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    valeurs.put(rs.getString("valeur"), rs.getInt("n"));
                }
            }
        }
        if (!valeurs.isEmpty()) {
            facettes.put(nom, valeurs);
        }
    }

    private void facettesAttributs(Connection c, FiltreSql.Filtre f,
                                   Map<String, Map<String, Integer>> facettes) throws SQLException {
        String sql = "SELECT a.nom AS attribut, a.valeur AS valeur, COUNT(DISTINCT p.id) AS n" + DEPUIS
                + " JOIN attribut a ON a.produit_id = p.id" + f.where()
                + " GROUP BY a.nom, a.valeur ORDER BY a.nom, n DESC, a.valeur";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            lier(ps, f.params(), 1);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    facettes.computeIfAbsent(rs.getString("attribut"), k -> new LinkedHashMap<>())
                            .put(rs.getString("valeur"), rs.getInt("n"));
                }
            }
        }
    }

    /** Fragments fixes choisis par l'énumération : jamais de texte venant de l'utilisateur. */
    private static String ordre(Tri tri) {
        return switch (tri) {
            case PRIX_CROISSANT -> "MIN(o.prix) ASC, p.id";
            case PRIX_DECROISSANT -> "MIN(o.prix) DESC, p.id";
            case NOUVEAUTE -> "p.date_creation DESC, p.id DESC";
            case PERTINENCE -> "p.nom, p.id";
        };
    }

    private static int lier(PreparedStatement ps, List<Object> params, int depuis) throws SQLException {
        int i = depuis;
        for (Object v : params) {
            ps.setObject(i++, v);
        }
        return i;
    }
}

