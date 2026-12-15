package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import sn.isep.marche.modele.Role;
import sn.isep.marche.service.Session;

/** Fenêtre principale : même barre latérale sur tous les écrans, menu adapté au rôle (EF-29). */
public class FenetrePrincipale extends JFrame {
    private final CardLayout cartes = new CardLayout();
    private final JPanel centre = new JPanel(cartes);
    private final JPanel menu = new JPanel();
    private final List<JButton> boutons = new ArrayList<>();

    public FenetrePrincipale() {
        super("Place de marché");
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Ui.VERT);
        menu.setPreferredSize(new Dimension(200, 0));

        JLabel logo = new JLabel("Place de marché");
        logo.setFont(Ui.TITRE.deriveFont(16f));
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(18, 16, 18, 16));
        menu.add(logo);

        if (Session.aLeRole(Role.VENDEUR) || Session.aLeRole(Role.ADMIN)) {
            ajouter("Tableau de bord", new PanneauAccueil());
        }
        ajouter("Rechercher", new PanneauRecherche());
        if (Session.aLeRole(Role.CLIENT)) {
           ajouter("Mon panier", new PanneauPanier());
           ajouter("Mes commandes", new PanneauMesCommandes());
}
        if (Session.aLeRole(Role.ADMIN)) {
            ajouter("Catégories", new PanneauCategories());
        }
        if (Session.aLeRole(Role.VENDEUR)) {
            ajouter("Mes offres", new PanneauMesOffres());
            ajouter("Expéditions", new PanneauExpeditions());
            ajouter("Mon relevé", new PanneauReleve());
        }
        if (Session.aLeRole(Role.ADMIN)) {
            ajouter("Commissions", new PanneauReleve());
        }
        if (Session.aLeRole(Role.VENDEUR) || Session.aLeRole(Role.ADMIN)) {
            ajouter("Nouveau produit", new PanneauNouveauProduit());
        }
        menu.add(Box.createVerticalGlue());
        JButton sortie = Ui.boutonMenu("Se déconnecter");
        sortie.addActionListener(e -> deconnecter());
        menu.add(sortie);

        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(Color.WHITE);
        entete.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xD5DDDD)));
        JLabel qui = new JLabel(Session.utilisateur().getNom() + "  -  " + roles());
        qui.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        qui.setFont(Ui.POLICE_GRAS);
        entete.add(qui, BorderLayout.EAST);

        JPanel droite = new JPanel(new BorderLayout());
        droite.add(entete, BorderLayout.NORTH);
        droite.add(centre, BorderLayout.CENTER);

        add(menu, BorderLayout.WEST);
        add(droite, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 660));
        pack();
        setLocationRelativeTo(null);
        if (!boutons.isEmpty()) {
            boutons.get(0).doClick();
        }
    }

    private void ajouter(String titre, JComponent panneau) {
        centre.add(panneau, titre);
        JButton b = Ui.boutonMenu(titre);
        b.addActionListener(e -> {
            cartes.show(centre, titre);
            for (JButton autre : boutons) {
                autre.setBackground(autre == b ? Ui.OR : Ui.VERT);
            }
            ((Ecran) panneau).rafraichir();
        });
        boutons.add(b);
        menu.add(b);
    }

    private String roles() {
        StringBuilder s = new StringBuilder();
        for (Role r : Role.values()) {
            if (Session.aLeRole(r)) {
                s.append(s.length() == 0 ? "" : ", ").append(r.name());
            }
        }
        return s.toString();
    }

    private void deconnecter() {
        if (Ui.confirmer(this, "Voulez-vous vraiment vous déconnecter ?")) {
            Session.fermer();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
