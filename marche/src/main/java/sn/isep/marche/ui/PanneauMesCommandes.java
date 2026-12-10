package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import sn.isep.marche.modele.Commande;
import sn.isep.marche.modele.Paiement;
import sn.isep.marche.modele.Remboursement;
import sn.isep.marche.modele.StatutPaiement;
import sn.isep.marche.service.CommandeService;
import sn.isep.marche.service.PaiementService;
import sn.isep.marche.service.RemboursementService;
import sn.isep.marche.service.Session;

public class PanneauMesCommandes extends JPanel implements Ecran {

    private final CommandeService commandeService = new CommandeService();
    private final PaiementService paiementService = new PaiementService();
    private final RemboursementService remboursementService =
            new RemboursementService();

    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{
                "N° Commande",
                "Date",
                "Statut",
                "Adresse de livraison"
            }, 0) {

        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };

    private final JTable tableau = new JTable(modele);
    private final JLabel message = Ui.erreur();

    public PanneauMesCommandes() {

        setLayout(new BorderLayout(15, 15));
        setBackground(Ui.FOND);

        JPanel contenu = new JPanel(new BorderLayout(10, 10));
        contenu.setBackground(Ui.FOND);
        contenu.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        contenu.add(Ui.titre("Mes commandes"), BorderLayout.NORTH);

        tableau.setRowHeight(30);
        tableau.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        contenu.add(new JScrollPane(tableau), BorderLayout.CENTER);

        JButton actualiser = Ui.bouton("Actualiser");
        JButton payer = Ui.bouton("Payer la commande");
        JButton rembourser = Ui.bouton("Demander un remboursement");
        JButton historique = Ui.bouton("Mes remboursements");

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutons.setBackground(Ui.FOND);
        boutons.add(actualiser);
        boutons.add(payer);
        boutons.add(rembourser);
        boutons.add(historique);

        JPanel bas = new JPanel(new BorderLayout(5, 5));
        bas.setBackground(Ui.FOND);
        bas.add(boutons, BorderLayout.NORTH);
        bas.add(message, BorderLayout.SOUTH);

        contenu.add(bas, BorderLayout.SOUTH);

        add(contenu, BorderLayout.CENTER);

        actualiser.addActionListener(e -> rafraichir());
        payer.addActionListener(e -> payerCommande());
        rembourser.addActionListener(e -> demanderRemboursement());
        historique.addActionListener(e -> afficherRemboursements());

        rafraichir();
    }

    private long obtenirCommandeSelectionnee() {

        int ligne = tableau.getSelectedRow();

        if (ligne == -1) {
            Ui.message(message,
                    "Sélectionnez d'abord une commande.",
                    false);
            return -1;
        }

        return Long.parseLong(
                modele.getValueAt(ligne, 0).toString());
    }

    private void payerCommande() {

        long commandeId = obtenirCommandeSelectionnee();

        if (commandeId == -1) {
            return;
        }

        String statut = modele.getValueAt(
                tableau.getSelectedRow(), 2).toString();

        if (!statut.equals("EN_ATTENTE")) {
            Ui.message(message,
                    "Cette commande ne peut pas être payée.",
                    false);
            return;
        }

        Ui.executer(this,
                () -> commandeService.calculerMontant(commandeId),
                montant -> {

                    if (montant == null
                            || montant.compareTo(BigDecimal.ZERO) <= 0) {

                        Ui.message(message,
                                "Le montant de cette commande est invalide.",
                                false);
                        return;
                    }

                    boolean confirmer = Ui.confirmer(
                            this,
                            "Montant à payer : " + Ui.fcfa(montant)
                            + "\n\nVoulez-vous continuer ?");

                    if (confirmer) {
                        enregistrerPaiement(commandeId, montant);
                    }
                });
    }

    private void enregistrerPaiement(
            long commandeId, BigDecimal montant) {

        String transaction = "TX-" + UUID.randomUUID()
                .toString().replace("-", "").substring(0, 12);

        Paiement paiement = new Paiement(
                commandeId,
                transaction,
                montant,
                StatutPaiement.EN_COURS
        );

        Ui.executer(this,
                () -> paiementService.initierPaiement(paiement),
                paiementId -> {

                    Ui.message(message,
                            "Paiement initié. Transaction : " + transaction,
                            true);

                    simulerPaiement(paiementId);
                });
    }

    private void simulerPaiement(long paiementId) {

        boolean reussi = Ui.confirmer(
                this,
                "SIMULATEUR DE PAIEMENT\n\n"
                + "Voulez-vous simuler un paiement réussi ?\n\n"
                + "Oui : paiement réussi\n"
                + "Non : paiement échoué");

        if (reussi) {

            Ui.executer(this,
                    () -> {
                        paiementService.confirmerPaiement(paiementId);
                        return null;
                    },
                    resultat -> {

                        Ui.message(message,
                                "Paiement réussi ! Commande PAYEE.",
                                true);

                        rafraichir();
                    });

        } else {

            Ui.executer(this,
                    () -> {
                        paiementService.marquerPaiementEchoue(paiementId);
                        return null;
                    },
                    resultat -> {

                        Ui.message(message,
                                "Paiement échoué. Vous pourrez réessayer.",
                                false);

                        rafraichir();
                    });
        }
    }

    private void demanderRemboursement() {

        long commandeId = obtenirCommandeSelectionnee();

        if (commandeId == -1) {
            return;
        }

        String statut = modele.getValueAt(
                tableau.getSelectedRow(), 2).toString();

        if (!statut.equals("PAYEE")) {
            Ui.message(message,
                    "Seules les commandes payées peuvent être remboursées.",
                    false);
            return;
        }

        Ui.executer(this,
                () -> paiementService.listerPaiements(commandeId),
                paiements -> traiterPaiementPourRemboursement(paiements));
    }

    private void traiterPaiementPourRemboursement(
            List<Paiement> paiements) {

        Paiement paiementReussi = null;

        for (Paiement paiement : paiements) {

            if (paiement.getStatut() == StatutPaiement.REUSSI) {
                paiementReussi = paiement;
                break;
            }
        }

        if (paiementReussi == null) {
            Ui.message(message,
                    "Aucun paiement réussi trouvé pour cette commande.",
                    false);
            return;
        }

        String motif = JOptionPane.showInputDialog(
                this,
                "Indiquez le motif du remboursement :",
                "Demande de remboursement",
                JOptionPane.QUESTION_MESSAGE);

        if (motif == null) {
            return;
        }

        if (motif.isBlank()) {
            Ui.message(message,
                    "Le motif du remboursement est obligatoire.",
                    false);
            return;
        }

        Paiement paiement = paiementReussi;

        boolean confirmer = Ui.confirmer(
                this,
                "Montant demandé : " + Ui.fcfa(paiement.getMontant())
                + "\nMotif : " + motif
                + "\n\nConfirmer la demande de remboursement ?");

        if (!confirmer) {
            return;
        }

        Ui.executer(this,
                () -> remboursementService.demanderRemboursement(
                        paiement.getId(),
                        paiement.getMontant(),
                        motif.trim()),
                remboursementId -> {

                    Ui.message(message,
                            "Demande de remboursement enregistrée. "
                            + "N° remboursement : " + remboursementId
                            + " | Statut : EN_ATTENTE",
                            true);
                });
    }

    private void afficherRemboursements() {

        long commandeId = obtenirCommandeSelectionnee();

        if (commandeId == -1) {
            return;
        }

        Ui.executer(this, () -> {

            List<Paiement> paiements =
                    paiementService.listerPaiements(commandeId);

            List<Object[]> lignes = new ArrayList<>();

            for (Paiement paiement : paiements) {

                List<Remboursement> remboursements =
                        remboursementService.listerRemboursements(
                                paiement.getId());

                for (Remboursement remboursement : remboursements) {

                    lignes.add(new Object[]{
                        remboursement.getId(),
                        remboursement.getMontant(),
                        remboursement.getMotif(),
                        remboursement.getStatut(),
                        remboursement.getDateDemande(),
                        remboursement.getDateTraitement()
                    });
                }
            }

            return lignes;

        }, lignes -> {

            if (lignes.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Aucune demande de remboursement pour cette commande.",
                        "Mes remboursements",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            DefaultTableModel modeleRemboursements =
                    new DefaultTableModel(
                            new Object[]{
                                "N°",
                                "Montant",
                                "Motif",
                                "Statut",
                                "Date demande",
                                "Date traitement"
                            }, 0) {

                @Override
                public boolean isCellEditable(int ligne, int colonne) {
                    return false;
                }
            };

            for (Object[] ligne : lignes) {
                modeleRemboursements.addRow(ligne);
            }

            JTable tableauRemboursements =
                    new JTable(modeleRemboursements);

            tableauRemboursements.setRowHeight(28);

            JScrollPane scrollPane =
                    new JScrollPane(tableauRemboursements);

            scrollPane.setPreferredSize(
                    new java.awt.Dimension(750, 250));

            JOptionPane.showMessageDialog(
                    this,
                    scrollPane,
                    "Historique des remboursements - Commande "
                    + commandeId,
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }

    @Override
    public void rafraichir() {

        Ui.executer(this,
                () -> commandeService.listerCommandes(
                        Session.utilisateurId()),
                commandes -> {

                    modele.setRowCount(0);

                    for (Commande commande : commandes) {

                        modele.addRow(new Object[]{
                            commande.getId(),
                            Ui.date(commande.getDateCreation()),
                            commande.getStatut(),
                            commande.getAdresseLivraison()
                        });
                    }

                    Ui.message(message,
                            commandes.isEmpty()
                                    ? "Vous n'avez pas encore de commande."
                                    : "Commandes chargées avec succès.",
                            true);
                });
    }
}
