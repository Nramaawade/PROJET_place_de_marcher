package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import sn.isep.marche.modele.LignePanier;
import sn.isep.marche.modele.Panier;
import sn.isep.marche.service.PanierService;
import sn.isep.marche.service.CommandeService;
import sn.isep.marche.service.Session;

public class PanneauPanier extends JPanel implements Ecran {

    private final PanierService panierService = new PanierService();
    private final CommandeService commandeService = new CommandeService();

    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{"ID Offre", "Produit", "Quantité", "Prix unitaire", "Sous-total"}, 0) {

        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };

    private final JTable tableau = new JTable(modele);

    private final JLabel total = new JLabel("Total : 0 FCFA");
    private final JLabel message = Ui.erreur();

    public PanneauPanier() {

        setLayout(new BorderLayout(15, 15));
        setBackground(Ui.FOND);

        JPanel contenu = new JPanel(new BorderLayout(10, 10));
        contenu.setBackground(Ui.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        contenu.add(Ui.titre("Mon panier"), BorderLayout.NORTH);

        tableau.setRowHeight(30);
        tableau.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);

        contenu.add(new JScrollPane(tableau), BorderLayout.CENTER);

        JButton modifier = Ui.bouton("Modifier quantité");
        JButton supprimer = Ui.bouton("Supprimer");
        JButton vider = Ui.bouton("Vider le panier");
        JButton actualiser = Ui.bouton("Actualiser");
        JButton commander = Ui.bouton("Passer la commande");

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutons.setBackground(Ui.FOND);

        boutons.add(modifier);
        boutons.add(supprimer);
        boutons.add(vider);
        boutons.add(actualiser);
        boutons.add(commander);

        JPanel bas = new JPanel(new GridLayout(3, 1, 5, 5));
        bas.setBackground(Ui.FOND);
        bas.add(boutons);
        bas.add(total);
        bas.add(message);

        contenu.add(bas, BorderLayout.SOUTH);

        add(contenu, BorderLayout.CENTER);

        modifier.addActionListener(e -> modifierQuantite());
        supprimer.addActionListener(e -> supprimerOffre());
        vider.addActionListener(e -> viderPanier());
        actualiser.addActionListener(e -> rafraichir());
        commander.addActionListener(e -> passerCommande());

        rafraichir();
    }

    @Override
    public void rafraichir() {

        Ui.executer(this,
                () -> panierService.consulterPanier(Session.utilisateurId()),
                panier -> afficherPanier(panier));
    }

    private void afficherPanier(Panier panier) {

        modele.setRowCount(0);

        for (LignePanier ligne : panier.getLignes()) {

            modele.addRow(new Object[]{
                ligne.getOffre().id(),
                "Produit #" + ligne.getOffre().produitId(),
                ligne.getQuantite(),
                Ui.fcfa(ligne.getOffre().prix()),
                Ui.fcfa(ligne.calculerSousTotal())
            });
        }

        total.setText("Total : " + Ui.fcfa(panier.calculerTotal()));

        Ui.message(message, panier.getLignes().isEmpty()
                ? "Votre panier est vide."
                : "Panier chargé avec succès.",
                true);
    }

    private void passerCommande() {

        if (modele.getRowCount() == 0) {
            Ui.message(message, "Votre panier est vide.", false);
            return;
        }

        JTextField adresse = new JTextField(25);

        JPanel formulaire = new JPanel(new GridLayout(2, 1, 5, 5));
        formulaire.add(new JLabel("Adresse de livraison :"));
        formulaire.add(adresse);

        int choix = JOptionPane.showConfirmDialog(
                this,
                formulaire,
                "Passer la commande",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (choix != JOptionPane.OK_OPTION) {
            return;
        }

        String adresseLivraison = adresse.getText().trim();

        if (adresseLivraison.isEmpty()) {
            Ui.message(message,
                    "Veuillez saisir votre adresse de livraison.",
                    false);
            return;
        }

        if (!Ui.confirmer(this,
                "Voulez-vous confirmer votre commande ?")) {
            return;
        }

        Ui.executer(this,
                () -> commandeService.creerCommande(
                        Session.utilisateurId(),
                        adresseLivraison
                ),
                commandeId -> {

                    Ui.message(message,
                            "Commande créée avec succès ! Numéro : "
                            + commandeId,
                            true);

                    rafraichir();
                });
    }

    private long offreSelectionnee() {

        int ligne = tableau.getSelectedRow();

        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un article.");
            return -1;
        }

        return Long.parseLong(modele.getValueAt(ligne, 0).toString());
    }

    private void modifierQuantite() {

        long offreId = offreSelectionnee();

        if (offreId == -1) {
            return;
        }

        String saisie = JOptionPane.showInputDialog(
                this, "Nouvelle quantité :");

        if (saisie == null) {
            return;
        }

        try {

            int quantite = Integer.parseInt(saisie.trim());

            Ui.executer(this, () -> {
                panierService.modifierQuantite(
                        Session.utilisateurId(), offreId, quantite);
                return null;
            }, resultat -> rafraichir());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez saisir un nombre entier valide.");
        }
    }

    private void supprimerOffre() {

        long offreId = offreSelectionnee();

        if (offreId == -1) {
            return;
        }

        if (!Ui.confirmer(this,
                "Voulez-vous vraiment supprimer cet article ?")) {
            return;
        }

        Ui.executer(this, () -> {
            panierService.supprimerOffre(
                    Session.utilisateurId(), offreId);
            return null;
        }, resultat -> rafraichir());
    }

    private void viderPanier() {

        if (modele.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Votre panier est déjà vide.");
            return;
        }

        if (!Ui.confirmer(this,
                "Voulez-vous vraiment vider votre panier ?")) {
            return;
        }

        Ui.executer(this, () -> {
            panierService.viderPanier(Session.utilisateurId());
            return null;
        }, resultat -> rafraichir());
    }
}