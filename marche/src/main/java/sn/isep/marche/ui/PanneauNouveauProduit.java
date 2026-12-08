package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import sn.isep.marche.modele.Attribut;
import sn.isep.marche.modele.Categorie;
import sn.isep.marche.modele.Produit;
import sn.isep.marche.service.CatalogueService;
import sn.isep.marche.service.MetierException;

/** Création d'une fiche produit : nom, marque, description, catégorie et attributs (EF-06). */
public class PanneauNouveauProduit extends JPanel implements Ecran {
    private final CatalogueService catalogue = new CatalogueService();
    private final JTextField nom = new JTextField(28);
    private final JTextField marque = new JTextField(20);
    private final JTextArea description = new JTextArea(4, 28);
    private final JComboBox<Categorie> categorie = new JComboBox<>();
    private final JTextField nomAttribut = new JTextField(12);
    private final JTextField valeurAttribut = new JTextField(14);
    private final DefaultTableModel attributs = new DefaultTableModel(new String[] {"Attribut", "Valeur"}, 0) {
        @Override
        public boolean isCellEditable(int l, int c) {
            return false;
        }
    };
    private final JTable tableAttributs = new JTable(attributs);
    private final JLabel erreurNom = Ui.erreur();
    private final JLabel erreurCategorie = Ui.erreur();
    private final JLabel erreurAttribut = Ui.erreur();
    private final JLabel statut = Ui.erreur();

    public PanneauNouveauProduit() {
        super(new BorderLayout(16, 16));
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        add(Ui.titre("Nouveau produit"), BorderLayout.NORTH);
        add(formulaire(), BorderLayout.CENTER);

        categorie.setPreferredSize(new Dimension(240, 26));
        categorie.setRenderer((liste, valeur, i, sel, focus) -> {
            JLabel l = new JLabel(valeur == null ? "" : valeur.nom());
            l.setOpaque(true);
            l.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            if (sel) {
                l.setBackground(liste.getSelectionBackground());
                l.setForeground(liste.getSelectionForeground());
            }
            return l;
        });
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
    }

    private JPanel formulaire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(6, 4, 6, 8);

        g.gridy = 0; g.gridx = 0; p.add(new JLabel("Nom *"), g);
        g.gridx = 1; p.add(nom, g);
        g.gridx = 2; p.add(erreurNom, g);
        g.gridy = 1; g.gridx = 0; p.add(new JLabel("Marque"), g);
        g.gridx = 1; p.add(marque, g);
        g.gridy = 2; g.gridx = 0; p.add(new JLabel("Catégorie *"), g);
        g.gridx = 1; p.add(categorie, g);
        g.gridx = 2; p.add(erreurCategorie, g);
        g.gridy = 3; g.gridx = 0; p.add(new JLabel("Description"), g);
        g.gridx = 1; p.add(new JScrollPane(description), g);

        g.gridy = 4; g.gridx = 0; p.add(new JLabel("Attributs"), g);
        JPanel saisie = new JPanel();
        saisie.setOpaque(false);
        saisie.add(new JLabel("Nom"));
        saisie.add(nomAttribut);
        saisie.add(new JLabel("Valeur"));
        saisie.add(valeurAttribut);
        JButton ajouter = Ui.bouton("Ajouter");
        ajouter.addActionListener(e -> ajouterAttribut());
        saisie.add(ajouter);
        g.gridx = 1; p.add(saisie, g);
        g.gridx = 2; p.add(erreurAttribut, g);
        nomAttribut.setToolTipText("Nom (ex. Couleur)");
        valeurAttribut.setToolTipText("Valeur (ex. Noir)");

        JScrollPane defile = new JScrollPane(tableAttributs);
        defile.setPreferredSize(new Dimension(320, 120));
        g.gridy = 5; g.gridx = 1; p.add(defile, g);
        JButton retirer = Ui.bouton("Retirer la ligne");
        retirer.addActionListener(e -> {
            int l = tableAttributs.getSelectedRow();
            if (l >= 0) {
                attributs.removeRow(l);
            }
        });
        g.gridx = 2; p.add(retirer, g);

        JButton creer = Ui.bouton("Créer le produit");
        creer.addActionListener(e -> creer());
        g.gridy = 6; g.gridx = 1; p.add(creer, g);
        g.gridy = 7; g.gridx = 1; g.gridwidth = 2; p.add(statut, g);
        g.gridy = 8; g.weighty = 1; p.add(new JLabel(), g);
        return p;
    }

    @Override
    public void rafraichir() {
        Ui.executer(catalogue::toutesLesCategories, liste -> {
            categorie.removeAllItems();
            liste.forEach(categorie::addItem);
        }, m -> Ui.message(statut, m, false));
    }

    private void ajouterAttribut() {
        Ui.message(erreurAttribut, "", true);
        String n = nomAttribut.getText().trim();
        String v = valeurAttribut.getText().trim();
        List<Attribut> essai = lireAttributs();
        essai.add(new Attribut(n, v));
        try {
            CatalogueService.validerAttributs(essai);
        } catch (MetierException e) {
            Ui.message(erreurAttribut, e.getMessage(), false);
            return;
        }
        attributs.addRow(new Object[] {n, v});
        nomAttribut.setText("");
        valeurAttribut.setText("");
        nomAttribut.requestFocusInWindow();
    }

    private List<Attribut> lireAttributs() {
        List<Attribut> liste = new ArrayList<>();
        for (int i = 0; i < attributs.getRowCount(); i++) {
            liste.add(new Attribut((String) attributs.getValueAt(i, 0), (String) attributs.getValueAt(i, 1)));
        }
        return liste;
    }

    private void creer() {
        Ui.message(erreurNom, "", true);
        Ui.message(erreurCategorie, "", true);
        Ui.message(statut, "", true);
        Categorie c = (Categorie) categorie.getSelectedItem();
        String m = marque.getText().isBlank() ? null : marque.getText().trim();
        String d = description.getText().isBlank() ? null : description.getText().trim();
        Produit p = new Produit(0, c == null ? 0 : c.id(), nom.getText().trim(), d, m, LocalDateTime.now(),
                lireAttributs());
        boolean ok = true;
        try {
            CatalogueService.validerProduit(p);
        } catch (MetierException e) {
            Ui.message(erreurNom, e.getMessage(), false);
            ok = false;
        }
        if (c == null) {
            Ui.message(erreurCategorie, "Choisissez une catégorie.", false);
            ok = false;
        }
        if (!ok) {
            return;
        }
        Ui.executer(() -> catalogue.creerProduit(p), id -> {
            Ui.message(statut, "Produit « " + p.nom() + " » créé. Publiez maintenant une offre depuis « Mes offres ».",
                    true);
            nom.setText("");
            marque.setText("");
            description.setText("");
            attributs.setRowCount(0);
        }, msg -> Ui.message(statut, msg, false));
    }
}
