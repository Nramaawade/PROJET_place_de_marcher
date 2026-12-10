package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import sn.isep.marche.modele.Boutique;
import sn.isep.marche.modele.Role;
import sn.isep.marche.modele.TableauBordAdmin;
import sn.isep.marche.modele.TableauBordVendeur;
import sn.isep.marche.service.BoutiqueService;
import sn.isep.marche.service.Session;
import sn.isep.marche.service.TableauBordService;

/** Tableau de bord d'accueil du vendeur ou de l'administrateur (EF-31). */
public class PanneauAccueil extends JPanel implements Ecran {
    private final TableauBordService service = new TableauBordService();
    private final BoutiqueService boutiques = new BoutiqueService();
    private final boolean admin = Session.aLeRole(Role.ADMIN);
    private final JLabel sous = valeur();
    private final JLabel offres = valeur();
    private final JLabel ca = valeur();
    private final JLabel net = valeur();
    private final JLabel message = Ui.erreur();

    public PanneauAccueil() {
        super(new BorderLayout(12, 12));
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.add(Ui.titre(admin ? "Tableau de bord administrateur" : "Tableau de bord"), BorderLayout.NORTH);
        haut.add(message, BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);

        JPanel cartes = new JPanel(new GridLayout(0, 2, 12, 12));
        cartes.setOpaque(false);
        if (admin) {
            cartes.add(carte("Boutiques à valider", sous));
            cartes.add(carte("Boutiques actives", offres));
            cartes.add(carte("Ventes du mois", ca));
            cartes.add(carte("Commissions perçues ce mois", net));
        } else {
            cartes.add(carte("Sous-commandes à traiter", sous));
            cartes.add(carte("Offres à réapprovisionner", offres));
            cartes.add(carte("Chiffre d'affaires du mois", ca));
            cartes.add(carte("Net à reverser ce mois", net));
        }
        JPanel centre = new JPanel(new BorderLayout());
        centre.setOpaque(false);
        centre.add(cartes, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
    }

    private static JLabel valeur() {
        JLabel l = new JLabel("-");
        l.setFont(l.getFont().deriveFont(java.awt.Font.BOLD, 22f));
        l.setForeground(Ui.VERT);
        return l;
    }

    private static JPanel carte(String libelle, JLabel valeur) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xD5DDE0)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        p.add(new JLabel(libelle), BorderLayout.NORTH);
        p.add(valeur, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void rafraichir() {
        Ui.message(message, "", true);
        if (admin) {
            Ui.executer(service::pourLAdmin, this::montrerAdmin, m -> Ui.message(message, m, false));
            return;
        }
        Ui.executer(() -> {
            Boutique b = boutiques.consulterBoutique(Session.utilisateurId());
            return b == null ? null : service.pourLeVendeur(b.getId());
        }, t -> {
            if (t == null) {
                Ui.message(message, "Vous n'avez pas encore de boutique.", false);
            } else {
                montrerVendeur(t);
            }
        }, m -> Ui.message(message, m, false));
    }

    void montrerVendeur(TableauBordVendeur t) {
        sous.setText(String.valueOf(t.sousCommandesATraiter()));
        offres.setText(String.valueOf(t.offresSousLeSeuil()));
        ca.setText(Ui.fcfa(t.chiffreAffairesDuMois()));
        net.setText(Ui.fcfa(t.netDuMois()));
    }

    void montrerAdmin(TableauBordAdmin t) {
        sous.setText(String.valueOf(t.boutiquesAValider()));
        offres.setText(String.valueOf(t.boutiquesActives()));
        ca.setText(Ui.fcfa(t.ventesDuMois()));
        net.setText(Ui.fcfa(t.commissionsDuMois()));
    }
}

