package sn.isep.marche.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import sn.isep.marche.modele.CritereRecherche;

/**
 * Construit la clause WHERE d'une recherche. Le texte SQL ne contient que des fragments fixes
 * et des « ? » : les valeurs saisies par l'utilisateur voyagent dans params (PreparedStatement).
 */
public final class FiltreSql {
    public record Filtre(String where, List<Object> params) { }

    private FiltreSql() { }

    public static Filtre de(CritereRecherche c, List<Long> categorieIds) {
        StringBuilder w = new StringBuilder(" WHERE 1 = 1");
        List<Object> p = new ArrayList<>();

        if (c.texte() != null && !c.texte().isBlank()) {
            String motif = "%" + echapperLike(c.texte().trim()) + "%";
            w.append(" AND (p.nom LIKE ? OR p.description LIKE ?)");
            p.add(motif);
            p.add(motif);
        }
        if (categorieIds != null) {
            if (categorieIds.isEmpty()) {
                w.append(" AND 1 = 0");
            } else {
                w.append(" AND p.categorie_id IN (")
                        .append(String.join(",", java.util.Collections.nCopies(categorieIds.size(), "?")))
                        .append(")");
                p.addAll(categorieIds);
            }
        }
        if (c.prixMin() != null) {
            w.append(" AND o.prix >= ?");
            p.add(c.prixMin());
        }
        if (c.prixMax() != null) {
            w.append(" AND o.prix <= ?");
            p.add(c.prixMax());
        }
        if (c.boutiqueId() != null) {
            w.append(" AND o.boutique_id = ?");
            p.add(c.boutiqueId());
        }
        if (c.marque() != null && !c.marque().isBlank()) {
            w.append(" AND p.marque = ?");
            p.add(c.marque().trim());
        }
        if (c.disponibleSeulement()) {
            w.append(" AND (o.stock_physique - o.stock_reserve) > 0");
        }
        for (Map.Entry<String, String> e : c.attributs().entrySet()) {
            w.append(" AND EXISTS (SELECT 1 FROM attribut a2 WHERE a2.produit_id = p.id"
                    + " AND a2.nom = ? AND a2.valeur = ?)");
            p.add(e.getKey());
            p.add(e.getValue());
        }
        if (c.noteMin() != null) {
            w.append(" AND (SELECT AVG(av.note) FROM avis av"
                    + " JOIN ligne_commande lc ON lc.id = av.ligne_commande_id"
                    + " JOIN offre o2 ON o2.id = lc.offre_id WHERE o2.produit_id = p.id) >= ?");
            p.add(c.noteMin());
        }
        return new Filtre(w.toString(), p);
    }

    /** Un « % » ou un « _ » tapé par l'utilisateur doit être lu comme un caractère ordinaire. */
    static String echapperLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
