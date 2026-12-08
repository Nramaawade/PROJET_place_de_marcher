package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import sn.isep.marche.modele.Categorie;
import sn.isep.marche.service.CatalogueService;

/** Espace administrateur : l'arbre des catégories (EF-05). */
public class PanneauCategories extends JPanel implements Ecran {
    private static final Categorie RACINE = new Categorie(0, null, "(racine)", null);

    private final CatalogueService catalogue = new CatalogueService();
    private final DefaultMutableTreeNode noeudRacine = new DefaultMutableTreeNode("Catalogue");
    private final DefaultTreeModel modele = new DefaultTreeModel(noeudRacine);
    private final JTree arbre = new JTree(modele);
    private final JTextField nom = new JTextField(16);
    private final JTextField taux = new JTextField(6);
    private final JLabel erreurNom = Ui.erreur();
    private final JLabel erreurTaux = Ui.erreur();
    private final JLabel statut = Ui.erreur();
    private final JComboBox<Categorie> destination = new JComboBox<>();
    private List<Categorie> categories = List.of();

    public PanneauCategories() {
        super(new BorderLayout(16, 16));
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        add(Ui.titre("Catégories du catalogue"), BorderLayout.NORTH);

        arbre.setRootVisible(false);
        JScrollPane gauche = new JScrollPane(arbre);
        gauche.setPreferredSize(new Dimension(240, 0));
        add(gauche, BorderLayout.WEST);
        add(formulaire(), BorderLayout.CENTER);

        destination.setPreferredSize(new Dimension(180, 26));
        destination.setRenderer((liste, valeur, i, sel, focus) -> {
            JLabel l = new JLabel(valeur == null ? "" : valeur.nom());
            l.setOpaque(true);
            l.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            if (sel) {
                l.setBackground(liste.getSelectionBackground());
                l.setForeground(liste.getSelectionForeground());
            }
            return l;
        });
    }

    private JPanel formulaire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(6, 4, 6, 8);

        g.gridy = 0; g.gridx = 0; g.gridwidth = 3;
        p.add(sousTitre("Nouvelle catégorie"), g);
        g.gridwidth = 1;
        g.gridy = 1; g.gridx = 0; p.add(new JLabel("Nom"), g);
        g.gridx = 1; p.add(nom, g);
        g.gridx = 2; p.add(erreurNom, g);
        g.gridy = 2; g.gridx = 0; p.add(new JLabel("Taux (%)"), g);
        g.gridx = 1; p.add(taux, g);
        g.gridx = 2; p.add(erreurTaux, g);

        JButton sousSelection = Ui.bouton("Ajouter sous la sélection");
        JButton alaRacine = Ui.bouton("Ajouter à la racine");
        sousSelection.addActionListener(e -> ajouter(false));
        alaRacine.addActionListener(e -> ajouter(true));
        JPanel boutons = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        boutons.setOpaque(false);
        boutons.add(sousSelection);
        boutons.add(alaRacine);
        g.gridy = 3; g.gridx = 1; g.gridwidth = 2; p.add(boutons, g);

        g.gridy = 4; g.gridx = 0; g.gridwidth = 3;
        p.add(sousTitre("Déplacer la sélection"), g);
        g.gridwidth = 1;
        g.gridy = 5; g.gridx = 0; p.add(new JLabel("Parent"), g);
        g.gridx = 1; p.add(destination, g);
        JButton deplacer = Ui.bouton("Déplacer");
        deplacer.addActionListener(e -> deplacer());
        g.gridx = 2; p.add(deplacer, g);

        g.gridy = 6; g.gridx = 0; g.gridwidth = 3; p.add(statut, g);
        g.gridy = 7; g.weighty = 1; p.add(new JLabel(), g);
        return p;
    }

    private static JLabel sousTitre(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(Ui.POLICE_GRAS.deriveFont(15f));
        l.setForeground(Ui.VERT);
        return l;
    }

    @Override
    public void rafraichir() {
        Ui.executer(catalogue::toutesLesCategories, liste -> {
            categories = liste;
            construireArbre();
            destination.removeAllItems();
            destination.addItem(RACINE);
            liste.forEach(destination::addItem);
        }, m -> Ui.message(statut, m, false));
    }

    private void construireArbre() {
        noeudRacine.removeAllChildren();
        Map<Long, DefaultMutableTreeNode> noeuds = new HashMap<>();
        for (Categorie c : categories) {
            noeuds.put(c.id(), new DefaultMutableTreeNode(new Libelle(c)));
        }
        for (Categorie c : categories) {
            DefaultMutableTreeNode parent = c.parentId() == null ? noeudRacine : noeuds.get(c.parentId());
            (parent == null ? noeudRacine : parent).add(noeuds.get(c.id()));
        }
        modele.reload();
        for (int i = 0; i < arbre.getRowCount(); i++) {
            arbre.expandRow(i);
        }
    }

    private Categorie selection() {
        TreePath chemin = arbre.getSelectionPath();
        if (chemin == null) {
            return null;
        }
        Object o = ((DefaultMutableTreeNode) chemin.getLastPathComponent()).getUserObject();
        return o instanceof Libelle l ? l.categorie : null;
    }

    private void ajouter(boolean racine) {
        Ui.message(erreurNom, "", true);
        Ui.message(erreurTaux, "", true);
        Ui.message(statut, "", true);
        String n = nom.getText().trim();
        BigDecimal t = null;
        boolean ok = true;
        if (n.isEmpty()) {
            Ui.message(erreurNom, "Le nom est obligatoire.", false);
            ok = false;
        }
        if (!taux.getText().isBlank()) {
            try {
                t = new BigDecimal(taux.getText().trim().replace(',', '.')).divide(BigDecimal.valueOf(100), 4,
                        RoundingMode.HALF_UP);
                if (t.signum() < 0 || t.compareTo(BigDecimal.ONE) > 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                Ui.message(erreurTaux, "Entre 0 et 100.", false);
                ok = false;
            }
        }
        Categorie parent = racine ? null : selection();
        if (!racine && parent == null) {
            Ui.message(statut, "Sélectionnez d'abord la catégorie parente dans l'arbre.", false);
            ok = false;
        }
        if (!ok) {
            return;
        }
        BigDecimal taux4 = t;
        Long parentId = parent == null ? null : parent.id();
        Ui.executer(() -> catalogue.creerCategorie(n, parentId, taux4), id -> {
            nom.setText("");
            taux.setText("");
            Ui.message(statut, "Catégorie « " + n + " » créée.", true);
            rafraichir();
        }, m -> Ui.message(statut, m, false));
    }

    private void deplacer() {
        Ui.message(statut, "", true);
        Categorie c = selection();
        Categorie cible = (Categorie) destination.getSelectedItem();
        if (c == null) {
            Ui.message(statut, "Sélectionnez la catégorie à déplacer dans l'arbre.", false);
            return;
        }
        Long parentId = (cible == null || cible.id() == 0) ? null : cible.id();
        Ui.executer(() -> {
            catalogue.deplacerCategorie(c.id(), parentId);
            return Boolean.TRUE;
        }, ok -> {
            Ui.message(statut, "Catégorie « " + c.nom() + " » déplacée.", true);
            rafraichir();
        }, m -> Ui.message(statut, m, false));
    }

    /** Ce que l'arbre affiche pour une catégorie. */
    private static final class Libelle {
        private final Categorie categorie;

        private Libelle(Categorie categorie) {
            this.categorie = categorie;
        }

        @Override
        public String toString() {
            BigDecimal t = categorie.tauxCommission();
            return t == null ? categorie.nom()
                    : categorie.nom() + "  (commission " + t.multiply(BigDecimal.valueOf(100)).stripTrailingZeros()
                            .toPlainString() + " %)";
        }
    }
}
