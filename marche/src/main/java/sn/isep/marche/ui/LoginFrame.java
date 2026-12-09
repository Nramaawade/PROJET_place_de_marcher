 package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import sn.isep.marche.service.ConnexionService;
import sn.isep.marche.service.MetierException;
import sn.isep.marche.service.UtilisateurService;

/** Écran de connexion et d'inscription (EF-01, EF-29). */
public class LoginFrame extends JFrame {
    private static final String EMAIL = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";

    private final ConnexionService connexion = new ConnexionService();
    private final UtilisateurService utilisateurs = new UtilisateurService();
    private final JTabbedPane onglets = new JTabbedPane();

    private final JTextField cEmail = new JTextField(22);
    private final JPasswordField cMdp = new JPasswordField(22);
    private final JLabel cErrEmail = Ui.erreur();
    private final JLabel cErrMdp = Ui.erreur();
    private final JLabel cStatut = Ui.erreur();
    private final JButton cBouton = Ui.bouton("Se connecter");

    private final JTextField iNom = new JTextField(22);
    private final JTextField iEmail = new JTextField(22);
    private final JTextField iTel = new JTextField(22);
    private final JPasswordField iMdp = new JPasswordField(22);
    private final JLabel iErrNom = Ui.erreur();
    private final JLabel iErrEmail = Ui.erreur();
    private final JLabel iErrTel = Ui.erreur();
    private final JLabel iErrMdp = Ui.erreur();
    private final JLabel iStatut = Ui.erreur();
    private final JButton iBouton = Ui.bouton("Créer mon compte");

    public LoginFrame() {
        super("Place de marché - Connexion");
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(Ui.VERT);
        entete.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel titre = new JLabel("Place de marché");
        titre.setFont(Ui.TITRE);
        titre.setForeground(java.awt.Color.WHITE);
        entete.add(titre, BorderLayout.WEST);

        onglets.addTab("Connexion", panneauConnexion());
        onglets.addTab("Inscription", panneauInscription());

        add(entete, BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
        getRootPane().setDefaultButton(cBouton);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(640, 470));
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel panneauConnexion() {
        JPanel p = formulaire();
        ligne(p, 0, "E-mail", cEmail, cErrEmail);
        ligne(p, 1, "Mot de passe", cMdp, cErrMdp);
        pied(p, 2, cBouton, cStatut);
        cBouton.addActionListener(e -> seConnecter());
        return p;
    }

    private JPanel panneauInscription() {
        JPanel p = formulaire();
        ligne(p, 0, "Nom complet", iNom, iErrNom);
        ligne(p, 1, "E-mail", iEmail, iErrEmail);
        ligne(p, 2, "Téléphone", iTel, iErrTel);
        ligne(p, 3, "Mot de passe", iMdp, iErrMdp);
        pied(p, 4, iBouton, iStatut);
        iBouton.addActionListener(e -> sInscrire());
        return p;
    }

    private void seConnecter() {
        Ui.message(cErrEmail, "", true);
        Ui.message(cErrMdp, "", true);
        Ui.message(cStatut, "", true);
        String email = cEmail.getText().trim();
        String mdp = new String(cMdp.getPassword());
        boolean ok = true;
        if (!email.matches(EMAIL)) {
            Ui.message(cErrEmail, "Saisissez une adresse e-mail valide.", false);
            ok = false;
        }
        if (mdp.isEmpty()) {
            Ui.message(cErrMdp, "Le mot de passe est obligatoire.", false);
            ok = false;
        }
        if (!ok) {
            return;
        }
        cBouton.setEnabled(false);
        Ui.executer(() -> connexion.connecter(email, mdp),
                u -> {
                    new FenetrePrincipale().setVisible(true);
                    dispose();
                },
                m -> {
                    cBouton.setEnabled(true);
                    Ui.message(cStatut, m, false);
                });
    }

    private void sInscrire() {
        for (JLabel l : new JLabel[] {iErrNom, iErrEmail, iErrTel, iErrMdp, iStatut}) {
            Ui.message(l, "", true);
        }
        String nom = iNom.getText().trim();
        String email = iEmail.getText().trim().toLowerCase();
        String tel = iTel.getText().trim();
        String mdp = new String(iMdp.getPassword());
        boolean ok = true;
        if (nom.isEmpty()) {
            Ui.message(iErrNom, "Le nom est obligatoire.", false);
            ok = false;
        }
        if (!email.matches(EMAIL)) {
            Ui.message(iErrEmail, "Saisissez une adresse e-mail valide.", false);
            ok = false;
        }
        if (!tel.matches("\\+?[0-9 ]{9,20}")) {
            Ui.message(iErrTel, "Numéro invalide (9 chiffres au minimum).", false);
            ok = false;
        }
        if (mdp.length() < 8) {
            Ui.message(iErrMdp, "Au moins 8 caractères.", false);
            ok = false;
        }
        if (!ok) {
            return;
        }
        iBouton.setEnabled(false);
        Ui.executer(() -> {
            try {
                return utilisateurs.inscrire(nom, email, tel, mdp);
            } catch (IllegalArgumentException e) {
                throw new MetierException(e.getMessage());
            }
        }, id -> {
            iBouton.setEnabled(true);
            cEmail.setText(email);
            cMdp.setText("");
            Ui.message(cStatut, "Compte créé. Vous pouvez vous connecter.", true);
            onglets.setSelectedIndex(0);
        }, m -> {
            iBouton.setEnabled(true);
            Ui.message(iStatut, m, false);
        });
    }

    private static JPanel formulaire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Ui.FOND);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        return p;
    }

    private static void ligne(JPanel p, int y, String libelle, JComponent champ, JLabel erreur) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = y;
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        p.add(new JLabel(libelle), g);
        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        p.add(champ, g);
        g.gridx = 2;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        p.add(erreur, g);
    }

    private static void pied(JPanel p, int y, JButton bouton, JLabel statut) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = y;
        g.gridx = 1;
        g.insets = new Insets(14, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        p.add(bouton, g);
        g.gridy = y + 1;
        g.insets = new Insets(4, 4, 4, 8);
        g.gridwidth = 2;
        p.add(statut, g);
    }
}

