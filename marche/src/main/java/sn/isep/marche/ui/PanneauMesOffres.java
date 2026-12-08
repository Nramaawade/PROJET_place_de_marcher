package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import sn.isep.marche.modele.Boutique;
import sn.isep.marche.modele.Categorie;
import sn.isep.marche.modele.EtatOffre;
import sn.isep.marche.modele.Offre;
import sn.isep.marche.modele.OffreVue;
import sn.isep.marche.modele.Produit;
import sn.isep.marche.service.BoutiqueService;
import sn.isep.marche.service.CatalogueService;
import sn.isep.marche.service.MetierException;
import sn.isep.marche.service.OffreService;
import sn.isep.marche.service.Session;
import sn.isep.marche.service.VendeurService;

/** Espace vendeur : ses offres, leur publication, leur activation (EF-07, EF-08). */
public class PanneauMesOffres extends JPanel implements Ecran {
    private static final int TAILLE_PAGE = 20;

    private final BoutiqueService boutiques = new BoutiqueService();
    private final CatalogueService catalogue = new CatalogueService();
    private final OffreService offres = new OffreService();
    private final VendeurService vendeur = new VendeurService();

    private final ModeleOffres modele = new ModeleOffres();
    private final JTable table = new JTable(modele);
    private final JLabel infoBoutique = new JLabel(" ");
    private final JLabel pageLabel = new JLabel("Page 1");
    private final JButton precedente = Ui.bouton("Précédente");
    private final JButton suivante = Ui.bouton("Suivante");
    private final JLabel statut = Ui.erreur();

    private final JComboBox<Categorie> categorie = new JComboBox<>();
    private final JComboBox<Produit> produit = new JComboBox<>();
    private final JTextField prix = new JTextField(8);
    private final JComboBox<EtatOffre> etat = new JComboBox<>(EtatOffre.values());
    private final JTextField stock = new JTextField(5);
    private final JTextField seuil = new JTextField(5);
    private final JLabel errProduit = Ui.erreur();
    private final JLabel errPrix = Ui.erreur();
    private final JLabel errStock = Ui.erreur();
    private final JLabel errSeuil = Ui.erreur();
    private final JButton publier = Ui.bouton("Publier l'offre");

    private Boutique boutique;
    private int page = 0;

    public PanneauMesOffres() {
        super(new BorderLayout(12, 12));
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.add(Ui.titre("Mes offres"), BorderLayout.NORTH);
        haut.add(infoBoutique, BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);

        table.setAutoCreateRowSorter(true);
        table.setRowHeight(26);
        DefaultTableCellRenderer droite = new DefaultTableCellRenderer();
        droite.setHorizontalAlignment(DefaultTableCellRenderer.RIGHT);
        table.setDefaultRenderer(BigDecimal.class, new DefaultTableCellRenderer() {
            @Override
            public void setValue(Object v) {
                setText(Ui.fcfa((BigDecimal) v));
                setHorizontalAlignment(RIGHT);
            }
        });
        table.setDefaultRenderer(Integer.class, droite);

        JPanel milieu = new JPanel(new BorderLayout(0, 8));
        milieu.setOpaque(false);
        milieu.add(new JScrollPane(table), BorderLayout.CENTER);
        milieu.add(barreActions(), BorderLayout.SOUTH);
        add(milieu, BorderLayout.CENTER);
        add(formulaire(), BorderLayout.SOUTH);

        categorie.setPreferredSize(new java.awt.Dimension(200, 26));
        produit.setPreferredSize(new java.awt.Dimension(200, 26));
        categorie.setRenderer((l, v, i, s, f) -> libelle(v == null ? "" : v.nom(), s, l));
        produit.setRenderer((l, v, i, s, f) -> libelle(v == null ? "" : v.nom(), s, l));
        categorie.addActionListener(e -> chargerProduits());
        precedente.addActionListener(e -> {
            page = Math.max(0, page - 1);
            chargerOffres();
        });
        suivante.addActionListener(e -> {
            page++;
            chargerOffres();
        });
        publier.addActionListener(e -> publier());
    }

    private static JLabel libelle(String texte, boolean selection, javax.swing.JList<?> liste) {
        JLabel l = new JLabel(texte);
        l.setOpaque(true);
        l.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        if (selection) {
            l.setBackground(liste.getSelectionBackground());
            l.setForeground(liste.getSelectionForeground());
        }
        return l;
    }

    private JPanel barreActions() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        JButton activer = Ui.bouton("Activer");
        JButton desactiver = Ui.bouton("Désactiver");
        activer.addActionListener(e -> changerActive(true));
        desactiver.addActionListener(e -> changerActive(false));
        p.add(activer);
        p.add(desactiver);
        p.add(precedente);
        p.add(pageLabel);
        p.add(suivante);
        p.add(statut);
        return p;
    }

    private JPanel formulaire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Ui.FOND);
        p.setBorder(BorderFactory.createTitledBorder("Publier une nouvelle offre"));
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(4, 6, 4, 6);
        g.gridy = 0;
        g.gridx = 0; p.add(new JLabel("Catégorie"), g);
        g.gridx = 1; p.add(categorie, g);
        g.gridx = 2; p.add(new JLabel("Produit"), g);
        g.gridx = 3; p.add(produit, g);
        g.gridx = 4; p.add(errProduit, g);
        g.gridy = 1;
        g.gridx = 0; p.add(new JLabel("Prix (FCFA)"), g);
        g.gridx = 1; p.add(prix, g);
        g.gridx = 2; p.add(new JLabel("État"), g);
        g.gridx = 3; p.add(etat, g);
        g.gridx = 4; p.add(errPrix, g);
        g.gridy = 2;
        g.gridx = 0; p.add(new JLabel("Stock"), g);
        g.gridx = 1; p.add(stock, g);
        g.gridx = 2; p.add(new JLabel("Seuil d'alerte"), g);
        g.gridx = 3; p.add(seuil, g);
        g.gridx = 4; p.add(errStock, g);
        g.gridy = 3; g.gridx = 3; p.add(errSeuil, g);
        g.gridy = 3; g.gridx = 1; p.add(publier, g);
        return p;
    }

    @Override
    public void rafraichir() {
        Ui.message(statut, "", true);
        Ui.executer(() -> {
            try {
                return boutiques.consulterBoutique(Session.utilisateurId());
            } catch (IllegalArgumentException e) {
                throw new MetierException(e.getMessage());
            }
        }, b -> {
            boutique = b;
            if (b == null) {
                infoBoutique.setText("Vous n'avez pas encore de boutique.");
                publier.setEnabled(false);
                modele.remplacer(List.of());
                return;
            }
            boolean validee = "VALIDEE".equals(b.getStatut());
            infoBoutique.setText("Boutique : " + b.getNom() + "  -  statut : " + b.getStatut()
                    + (validee ? "" : "   (en attente de validation : publication impossible)"));
            publier.setEnabled(validee);
            page = 0;
            chargerOffres();
            chargerCategories();
        }, m -> Ui.message(statut, m, false));
    }

    private void chargerCategories() {
        Ui.executer(catalogue::toutesLesCategories, liste -> {
            categorie.removeAllItems();
            liste.forEach(categorie::addItem);
        }, m -> Ui.message(statut, m, false));
    }

    private void chargerProduits() {
        Categorie c = (Categorie) categorie.getSelectedItem();
        produit.removeAllItems();
        if (c == null) {
            return;
        }
        Ui.executer(() -> catalogue.produitsDeLaCategorie(c.id(), 0, CatalogueService.TAILLE_PAGE_MAX),
                liste -> liste.forEach(produit::addItem), m -> Ui.message(statut, m, false));
    }

    private void chargerOffres() {
        if (boutique == null) {
            return;
        }
        long idBoutique = boutique.getId();
        int p = page;
        Ui.executer(() -> vendeur.mesOffres(Session.utilisateurId(), idBoutique, p, TAILLE_PAGE), r -> {
            modele.remplacer(r.offres());
            pageLabel.setText("Page " + (p + 1));
            precedente.setEnabled(p > 0);
            suivante.setEnabled(r.pageSuivante());
        }, m -> Ui.message(statut, m, false));
    }

    private void changerActive(boolean active) {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            Ui.message(statut, "Sélectionnez d'abord une offre dans le tableau.", false);
            return;
        }
        OffreVue o = modele.get(table.convertRowIndexToModel(ligne));
        Ui.executer(() -> {
            if (active) {
                offres.activer(Session.utilisateurId(), o.offreId());
            } else {
                offres.desactiver(Session.utilisateurId(), o.offreId());
            }
            return Boolean.TRUE;
        }, ok -> {
            Ui.message(statut, "Offre " + (active ? "activée." : "désactivée."), true);
            chargerOffres();
        }, m -> Ui.message(statut, m, false));
    }

    private void publier() {
        for (JLabel l : new JLabel[] {errProduit, errPrix, errStock, errSeuil, statut}) {
            Ui.message(l, "", true);
        }
        boolean ok = true;
        Produit pr = (Produit) produit.getSelectedItem();
        if (pr == null) {
            Ui.message(errProduit, "Choisissez un produit.", false);
            ok = false;
        }
        BigDecimal px = null;
        try {
            px = new BigDecimal(prix.getText().trim().replace(" ", "").replace(',', '.'));
            if (px.signum() <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Ui.message(errPrix, "Prix invalide.", false);
            ok = false;
        }
        Integer st = entier(stock, errStock);
        Integer se = entier(seuil, errSeuil);
        if (!ok || st == null || se == null || boutique == null) {
            return;
        }
        Offre nouvelle = new Offre(0, boutique.getId(), pr.id(), px, (EtatOffre) etat.getSelectedItem(),
                st, 0, se, true, 0);
        publier.setEnabled(false);
        Ui.executer(() -> offres.publier(Session.utilisateurId(), nouvelle), id -> {
            publier.setEnabled(true);
            prix.setText("");
            stock.setText("");
            seuil.setText("");
            Ui.message(statut, "Offre publiée.", true);
            chargerOffres();
        }, m -> {
            publier.setEnabled(true);
            Ui.message(statut, m, false);
        });
    }

    private static Integer entier(JTextField champ, JLabel erreur) {
        try {
            int v = Integer.parseInt(champ.getText().trim());
            if (v < 0) {
                throw new NumberFormatException();
            }
            return v;
        } catch (NumberFormatException e) {
            Ui.message(erreur, "Nombre entier positif.", false);
            return null;
        }
    }

    /** Tableau des offres, triable par colonne. */
    private static final class ModeleOffres extends AbstractTableModel {
        private static final String[] COLONNES = {"Produit", "Marque", "Prix", "État", "Stock", "Seuil", "Active"};
        private List<OffreVue> lignes = new ArrayList<>();

        void remplacer(List<OffreVue> nouvelles) {
            lignes = new ArrayList<>(nouvelles);
            fireTableDataChanged();
        }

        OffreVue get(int i) {
            return lignes.get(i);
        }

        @Override public int getRowCount() { return lignes.size(); }
        @Override public int getColumnCount() { return COLONNES.length; }
        @Override public String getColumnName(int c) { return COLONNES[c]; }

        @Override
        public Class<?> getColumnClass(int c) {
            return switch (c) {
                case 2 -> BigDecimal.class;
                case 4, 5 -> Integer.class;
                case 6 -> Boolean.class;
                default -> String.class;
            };
        }

        @Override
        public Object getValueAt(int r, int c) {
            OffreVue o = lignes.get(r);
            return switch (c) {
                case 0 -> o.produit();
                case 1 -> o.marque() == null ? "" : o.marque();
                case 2 -> o.prix();
                case 3 -> o.etat() == EtatOffre.NEUF ? "Neuf" : "Occasion";
                case 4 -> o.stockDisponible();
                case 5 -> o.seuilAlerte();
                default -> o.active();
            };
        }
    }
}

