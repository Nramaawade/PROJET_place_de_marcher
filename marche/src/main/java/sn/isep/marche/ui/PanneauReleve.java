package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import sn.isep.marche.modele.Boutique;
import sn.isep.marche.modele.ReleveVendeur;
import sn.isep.marche.modele.Role;
import sn.isep.marche.service.BoutiqueService;
import sn.isep.marche.service.CommissionService;
import sn.isep.marche.service.MetierException;
import sn.isep.marche.service.SaisieDate;
import sn.isep.marche.service.Session;

/**
 * Relevé de période (EF-23) : le vendeur voit son chiffre d'affaires, les commissions de la plateforme
 * et le net à reverser. L'administrateur voit les commissions perçues sur toute la plateforme.
 */
public class PanneauReleve extends JPanel implements Ecran {
    private final CommissionService commissions = new CommissionService();
    private final BoutiqueService boutiques = new BoutiqueService();
    private final boolean admin = Session.aLeRole(Role.ADMIN);

    private final JTextField debut = new JTextField(9);
    private final JTextField fin = new JTextField(9);
    private final JLabel infoBoutique = new JLabel(" ");
    private final JLabel erreur = Ui.erreur();
    private final JLabel ca = valeur();
    private final JLabel comm = valeur();
    private final JLabel net = valeur();
    private final JLabel nb = valeur();
    private Boutique boutique;

    public PanneauReleve() {
        super(new BorderLayout(12, 12));
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel haut = new JPanel();
        haut.setOpaque(false);
        haut.setLayout(new javax.swing.BoxLayout(haut, javax.swing.BoxLayout.Y_AXIS));
        JLabel titre = Ui.titre(admin ? "Commissions perçues" : "Mon relevé");
        titre.setAlignmentX(LEFT_ALIGNMENT);
        infoBoutique.setAlignmentX(LEFT_ALIGNMENT);
        haut.add(titre);
        haut.add(infoBoutique);

        JPanel periode = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        periode.setOpaque(false);
        periode.add(new JLabel("Du"));
        periode.add(debut);
        periode.add(new JLabel("au"));
        periode.add(fin);
        JButton afficher = Ui.bouton("Afficher");
        afficher.addActionListener(e -> afficher());
        periode.add(afficher);
        JButton mois = Ui.bouton("Ce mois-ci");
        mois.addActionListener(e -> {
            initialiserPeriode();
            afficher();
        });
        periode.add(mois);
        periode.setAlignmentX(LEFT_ALIGNMENT);
        erreur.setAlignmentX(LEFT_ALIGNMENT);
        haut.add(periode);
        haut.add(erreur);
        add(haut, BorderLayout.NORTH);

        JPanel chiffres = new JPanel(new GridLayout(0, 2, 12, 12));
        chiffres.setOpaque(false);
        chiffres.add(carte(admin ? "Ventes de la plateforme" : "Chiffre d'affaires", ca));
        chiffres.add(carte(admin ? "Commissions perçues" : "Commissions de la plateforme", comm));
        if (!admin) {
            chiffres.add(carte("Net à reverser", net));
        }
        chiffres.add(carte("Lignes vendues", nb));
        JPanel centre = new JPanel(new BorderLayout());
        centre.setOpaque(false);
        centre.add(chiffres, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        initialiserPeriode();
    }

    private static JLabel valeur() {
        JLabel l = new JLabel("-");
        l.setFont(l.getFont().deriveFont(java.awt.Font.BOLD, 22f));
        l.setForeground(Ui.VERT);
        return l;
    }

    private static JPanel carte(String libelle, JLabel valeur) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(java.awt.Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(0xD5DDE0)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        p.add(new JLabel(libelle), BorderLayout.NORTH);
        p.add(valeur, BorderLayout.CENTER);
        return p;
    }

    private void initialiserPeriode() {
        LocalDate auj = LocalDate.now();
        debut.setText(SaisieDate.formater(SaisieDate.debutDuMois(auj)));
        fin.setText(SaisieDate.formater(SaisieDate.finDuMois(auj)));
    }

    @Override
    public void rafraichir() {
        if (admin) {
            infoBoutique.setText("Toutes les boutiques");
            afficher();
            return;
        }
        Ui.executer(() -> boutiques.consulterBoutique(Session.utilisateurId()), b -> {
            boutique = b;
            infoBoutique.setText(b == null ? "Vous n'avez pas encore de boutique." : "Boutique : " + b.getNom());
            if (b != null) {
                afficher();
            }
        }, m -> Ui.message(erreur, m, false));
    }

    private void afficher() {
        Ui.message(erreur, "", true);
        LocalDate d;
        LocalDate f;
        try {
            d = SaisieDate.parser(debut.getText(), "La date de début");
            f = SaisieDate.parser(fin.getText(), "La date de fin");
            CommissionService.validerPeriode(d, f);
        } catch (MetierException e) {
            Ui.message(erreur, e.getMessage(), false);
            return;
        }
        if (!admin && boutique == null) {
            Ui.message(erreur, "Vous n'avez pas encore de boutique.", false);
            return;
        }
        Ui.executer(() -> admin ? commissions.commissionsPercues(d, f)
                : commissions.releve(boutique.getId(), d, f), this::montrer,
                m -> Ui.message(erreur, m, false));
    }

    private void montrer(ReleveVendeur r) {
        ca.setText(Ui.fcfa(r.chiffreAffaires()));
        comm.setText(Ui.fcfa(r.commissions()));
        net.setText(Ui.fcfa(r.netAReverser()));
        nb.setText(String.valueOf(r.nbLignes()));
    }
}
