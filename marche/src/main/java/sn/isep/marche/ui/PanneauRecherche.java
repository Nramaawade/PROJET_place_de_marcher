package sn.isep.marche.ui;

import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.AbstractTableModel;
import sn.isep.marche.modele.Categorie;
import sn.isep.marche.modele.CritereRecherche;
import sn.isep.marche.modele.ResultatRecherche;
import sn.isep.marche.modele.ResumeProduit;
import sn.isep.marche.modele.Tri;
import sn.isep.marche.service.CatalogueService;
import sn.isep.marche.service.MetierException;
import sn.isep.marche.service.RechercheService;
import sn.isep.marche.service.SaisieRecherche;

/** Recherche à facettes : texte, filtres, tri, pagination et compteurs par facette (EF-09 à EF-12, EF-30). */
public class PanneauRecherche extends JPanel implements Ecran {
    private static final Categorie TOUTES = new Categorie(0, null, "Toutes les catégories", null);
    private static final String[] COLONNES = {"Produit", "Marque", "À partir de", "Offres", "Note"};

    private final RechercheService recherche = new RechercheService();
    private final CatalogueService catalogue = new CatalogueService();
    private CritereRecherche critere = new CritereRecherche();
    private int numeroRequete = 0;
    private ResultatRecherche dernier;

    private final JTextField texte = new JTextField(22);
    private final JComboBox<Categorie> categorie = new JComboBox<>();
    private final JTextField prixMin = new JTextField(6);
    private final JTextField prixMax = new JTextField(6);
    private final JComboBox<Tri> tri = new JComboBox<>(Tri.values());
    private final JCheckBox disponible = new JCheckBox("En stock seulement");
    private final JLabel messages = Ui.erreur();
    private final JPanel facettes = new JPanel();
    private final JPanel filtresActifs = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
    private final ModeleResultats modele = new ModeleResultats();
    private final JTable table = new JTable(modele);
    private final JButton precedent = Ui.bouton("< Précédent");
    private final JButton suivant = Ui.bouton("Suivant >");
    private final JLabel pagination = new JLabel(" ");

    public PanneauRecherche() {
        super(new BorderLayout(12, 12));
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel haut = new JPanel();
        haut.setOpaque(false);
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        JLabel titre = Ui.titre("Rechercher un produit");
        JPanel barre = barre();
        titre.setAlignmentX(LEFT_ALIGNMENT);
        barre.setAlignmentX(LEFT_ALIGNMENT);
        filtresActifs.setAlignmentX(LEFT_ALIGNMENT);
        messages.setAlignmentX(LEFT_ALIGNMENT);
        haut.add(titre);
        haut.add(barre);
        filtresActifs.setOpaque(false);
        haut.add(filtresActifs);
        haut.add(messages);
        add(haut, BorderLayout.NORTH);

        facettes.setLayout(new BoxLayout(facettes, BoxLayout.Y_AXIS));
        facettes.setOpaque(false);
        JScrollPane gauche = new JScrollPane(facettes);
        gauche.setPreferredSize(new Dimension(230, 0));
        gauche.setBorder(BorderFactory.createTitledBorder("Affiner"));
        gauche.getViewport().setOpaque(false);
        gauche.setOpaque(false);
        add(gauche, BorderLayout.WEST);
         table.setRowHeight(24);
table.getColumnModel().getColumn(0).setPreferredWidth(260);

table.setToolTipText("Double-cliquez sur un produit pour voir ses offres.");

table.addMouseListener(new MouseAdapter() {
    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
            int ligne = table.getSelectedRow();

            if (ligne >= 0) {
                ResumeProduit produit = modele.get(
                    table.convertRowIndexToModel(ligne)
                );

                Window parent = SwingUtilities.getWindowAncestor(
                    PanneauRecherche.this
                );

                PanneauOffresProduit fenetre =
                    new PanneauOffresProduit(parent, produit);

                fenetre.setVisible(true);
            }
        }
    }
});

add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        bas.setOpaque(false);
        bas.add(precedent);
        bas.add(pagination);
        bas.add(suivant);
        add(bas, BorderLayout.SOUTH);

        categorie.setRenderer((liste, v, i, sel, focus) -> {
            JLabel l = new JLabel(v == null ? "" : v.nom());
            l.setOpaque(true);
            l.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            if (sel) {
                l.setBackground(liste.getSelectionBackground());
                l.setForeground(liste.getSelectionForeground());
            }
            return l;
        });
        categorie.setPreferredSize(new Dimension(200, 26));
        tri.setRenderer((liste, v, i, sel, focus) -> {
            JLabel l = new JLabel(v == null ? "" : libelleTri(v));
            l.setOpaque(true);
            l.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            if (sel) {
                l.setBackground(liste.getSelectionBackground());
                l.setForeground(liste.getSelectionForeground());
            }
            return l;
        });
        precedent.addActionListener(e -> changerPage(-1));
        suivant.addActionListener(e -> changerPage(1));
        texte.addActionListener(e -> nouvelleRecherche());
    }

    private JPanel barre() {
        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligne1.setOpaque(false);
        texte.setToolTipText("Mot du nom, de la marque ou de la description");
        ligne1.add(new JLabel("Recherche"));
        ligne1.add(texte);
        ligne1.add(categorie);
        JButton chercher = Ui.bouton("Rechercher");
        chercher.addActionListener(e -> nouvelleRecherche());
        ligne1.add(chercher);

        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligne2.setOpaque(false);
        ligne2.add(new JLabel("Prix de"));
        ligne2.add(prixMin);
        ligne2.add(new JLabel("à"));
        ligne2.add(prixMax);
        ligne2.add(new JLabel("FCFA"));
        ligne2.add(new JLabel("Trier par"));
        ligne2.add(tri);
        disponible.setOpaque(false);
        ligne2.add(disponible);

        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        ligne1.setAlignmentX(LEFT_ALIGNMENT);
        ligne2.setAlignmentX(LEFT_ALIGNMENT);
        p.add(ligne1);
        p.add(ligne2);
        return p;
    }

    private static String libelleTri(Tri t) {
        return switch (t) {
            case PERTINENCE -> "Pertinence";
            case PRIX_CROISSANT -> "Prix croissant";
            case PRIX_DECROISSANT -> "Prix décroissant";
            case NOUVEAUTE -> "Nouveautés";
        };
    }

    @Override
    public void rafraichir() {
        Ui.executer(catalogue::toutesLesCategories, liste -> {
            categorie.removeAllItems();
            categorie.addItem(TOUTES);
            liste.forEach(categorie::addItem);
            nouvelleRecherche();
        }, m -> Ui.message(messages, m, false));
    }

    /** Relit la saisie (texte, catégorie, prix, tri), garde les filtres de facettes et repart à la page 1. */
    private void nouvelleRecherche() {
        Ui.message(messages, "", true);
        try {
            BigDecimal min = SaisieRecherche.parserPrix(prixMin.getText(), "Le prix minimum");
            BigDecimal max = SaisieRecherche.parserPrix(prixMax.getText(), "Le prix maximum");
            Categorie c = (Categorie) categorie.getSelectedItem();
            critere.texte(texte.getText().isBlank() ? null : texte.getText().trim())
                    .categorieId(c == null || c.id() == 0 ? null : c.id())
                    .prixMin(min).prixMax(max)
                    .tri((Tri) tri.getSelectedItem())
                    .disponibleSeulement(disponible.isSelected())
                    .page(0);
            RechercheService.valider(critere);
        } catch (MetierException e) {
            Ui.message(messages, e.getMessage(), false);
            return;
        }
        lancer();
    }

    private void changerPage(int delta) {
        critere.page(Math.max(0, critere.page() + delta));
        lancer();
    }

    /** Exécute hors du thread graphique ; une réponse arrivée en retard n'écrase pas une plus récente. */
    private void lancer() {
        int mien = ++numeroRequete;
        CritereRecherche envoi = copie(critere);
        precedent.setEnabled(false);
        suivant.setEnabled(false);
        Ui.executer(() -> recherche.rechercher(envoi), r -> {
            if (mien == numeroRequete) {
                afficher(r);
            }
        }, m -> {
            if (mien == numeroRequete) {
                Ui.message(messages, m, false);
            }
        });
    }

    private static CritereRecherche copie(CritereRecherche c) {
        CritereRecherche n = new CritereRecherche().texte(c.texte()).categorieId(c.categorieId())
                .prixMin(c.prixMin()).prixMax(c.prixMax()).boutiqueId(c.boutiqueId()).marque(c.marque())
                .disponibleSeulement(c.disponibleSeulement()).noteMin(c.noteMin()).tri(c.tri())
                .page(c.page()).taille(c.taille());
        c.attributs().forEach(n::attribut);
        return n;
    }

    void afficher(ResultatRecherche r) {
        dernier = r;
        modele.remplacer(r.produits());
        int pages = Math.max(1, r.nbPages());
        pagination.setText(r.total() == 0 ? "Aucun produit trouvé"
                : r.total() + " produit(s) - page " + (r.page() + 1) + " / " + pages);
        precedent.setEnabled(r.page() > 0);
        suivant.setEnabled(r.page() + 1 < r.nbPages());
        construireFacettes(r.facettes());
        construireFiltresActifs();
    }

    private void construireFacettes(Map<String, Map<String, Integer>> donnees) {
        facettes.removeAll();
        donnees.forEach((nom, valeurs) -> {
            if (valeurs.isEmpty()) {
                return;
            }
            JLabel t = new JLabel(nom);
            t.setFont(Ui.POLICE_GRAS);
            t.setForeground(Ui.VERT);
            t.setBorder(BorderFactory.createEmptyBorder(8, 4, 2, 4));
            facettes.add(t);
            boolean cliquable = !SaisieRecherche.FACETTE_CATEGORIE.equals(nom)
                    && !SaisieRecherche.FACETTE_VENDEUR.equals(nom);
            valeurs.forEach((valeur, n) -> {
                if (cliquable) {
                    JButton b = new JButton(valeur + " (" + n + ")");
                    b.setBorderPainted(false);
                    b.setContentAreaFilled(false);
                    b.setHorizontalAlignment(JButton.LEFT);
                    b.setForeground(Ui.VERT);
                    b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
                    b.addActionListener(e -> {
                        SaisieRecherche.appliquerFacette(critere, nom, valeur);
                        lancer();
                    });
                    facettes.add(b);
                } else {
                    JLabel l = new JLabel(valeur + " (" + n + ")");
                    l.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 4));
                    facettes.add(l);
                }
            });
        });
        facettes.revalidate();
        facettes.repaint();
    }

    private void construireFiltresActifs() {
        filtresActifs.removeAll();
        if (critere.marque() != null) {
            filtresActifs.add(puce(SaisieRecherche.FACETTE_MARQUE, critere.marque()));
        }
        critere.attributs().forEach((nom, valeur) -> filtresActifs.add(puce(nom, valeur)));
        filtresActifs.revalidate();
        filtresActifs.repaint();
    }

    private JButton puce(String facette, String valeur) {
        JButton b = Ui.bouton(facette + " : " + valeur + "  x");
        b.addActionListener(e -> {
            SaisieRecherche.retirerFacette(critere, facette);
            lancer();
        });
        return b;
    }

    private static final class ModeleResultats extends AbstractTableModel {
        private List<ResumeProduit> lignes = List.of();

        void remplacer(List<ResumeProduit> nouvelles) {
            lignes = nouvelles;
            fireTableDataChanged();
        }
        ResumeProduit get(int index) {
    return lignes.get(index);
}

        @Override
        public int getRowCount() {
            return lignes.size();
        }

        @Override
        public int getColumnCount() {
            return COLONNES.length;
        }

        @Override
        public String getColumnName(int c) {
            return COLONNES[c];
        }

        @Override
        public Object getValueAt(int l, int c) {
            ResumeProduit p = lignes.get(l);
            return switch (c) {
                case 0 -> p.nom();
                case 1 -> p.marque() == null ? "" : p.marque();
                case 2 -> Ui.fcfa(p.prixMin());
                case 3 -> p.nbOffres();
                default -> p.noteMoyenne() == null ? "-" : String.format("%.1f / 5", p.noteMoyenne());
            };
        }
    }
}
