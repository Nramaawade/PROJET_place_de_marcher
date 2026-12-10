package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

import sn.isep.marche.modele.SousCommandeVue;
import sn.isep.marche.service.LivraisonService;
import sn.isep.marche.service.SuiviVendeurService;

/** Espace vendeur : préparer, expédier et suivre les sous-commandes de sa boutique (EF-25, EF-26, RG-13). */
public class PanneauExpeditions extends JPanel implements Ecran {
    private static final String[] COLONNES = {"N°", "Date", "Client", "Total", "Statut", "Transporteur",
        "N° de suivi", "Dernier événement"};

    private final SuiviVendeurService liste = new SuiviVendeurService();
    private final LivraisonService livraison = new LivraisonService();
    private final Modele modele = new Modele();
    private final JTable table = new JTable(modele);
    private final JButton commencer = Ui.bouton("Commencer la préparation");
    private final JButton expedier = Ui.bouton("Enregistrer l'expédition");
    private final JButton actualiser = Ui.bouton("Actualiser le suivi");
    private final JTextField transporteur = new JTextField(14);
    private final JTextField numero = new JTextField(18);
    private final JLabel statut = Ui.erreur();

    public PanneauExpeditions() {
        super(new BorderLayout(12, 12));
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        add(Ui.titre("Mes expéditions"), BorderLayout.NORTH);

        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> majBoutons());
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bas = new JPanel();
        bas.setOpaque(false);
        bas.setLayout(new javax.swing.BoxLayout(bas, javax.swing.BoxLayout.Y_AXIS));
        JPanel l1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        l1.setOpaque(false);
        l1.add(commencer);
        l1.add(actualiser);
        JPanel l2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        l2.setOpaque(false);
        l2.add(new JLabel("Transporteur"));
        l2.add(transporteur);
        l2.add(new JLabel("N° de suivi"));
        l2.add(numero);
        l2.add(expedier);
        JPanel l3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        l3.setOpaque(false);
        l3.add(statut);
        l1.setAlignmentX(LEFT_ALIGNMENT);
        l2.setAlignmentX(LEFT_ALIGNMENT);
        l3.setAlignmentX(LEFT_ALIGNMENT);
        bas.add(l1);
        bas.add(l2);
        bas.add(l3);
        add(bas, BorderLayout.SOUTH);

        commencer.addActionListener(e -> commencer());
        expedier.addActionListener(e -> expedier());
        actualiser.addActionListener(e -> actualiser());
        majBoutons();
    }

    @Override
    public void rafraichir() {
        Ui.executer(liste::mesSousCommandes, l -> {
            modele.remplacer(l);
            majBoutons();
        }, m -> Ui.message(statut, m, false));
    }

    private SousCommandeVue selection() {
        int l = table.getSelectedRow();
        return l < 0 ? null : modele.lignes.get(l);
    }

    private void majBoutons() {
        SousCommandeVue s = selection();
        commencer.setEnabled(s != null && s.peutCommencer());
        expedier.setEnabled(s != null && s.peutExpedier());
        transporteur.setEnabled(s != null && s.peutExpedier());
        numero.setEnabled(s != null && s.peutExpedier());
        actualiser.setEnabled(s != null && s.peutActualiser());
    }

    private void commencer() {
        SousCommandeVue s = selection();
        if (s == null || !Ui.confirmer(this, "Commencer la préparation de la sous-commande n° " + s.id() + " ?")) {
            return;
        }
        executerAction(() -> {
            livraison.commencerPreparation(s.id());
            return "Préparation commencée.";
        });
    }

    private void expedier() {
        SousCommandeVue s = selection();
        if (s == null) {
            return;
        }
        try {
            LivraisonService.validerExpedition(transporteur.getText(), numero.getText());
        } catch (sn.isep.marche.service.MetierException e) {
            Ui.message(statut, e.getMessage(), false);
            return;
        }
        executerAction(() -> {
            livraison.creerExpedition(s.id(), transporteur.getText(), numero.getText());
            return "Expédition enregistrée.";
        });
    }

    private void actualiser() {
        SousCommandeVue s = selection();
        if (s == null || s.expeditionId() == null) {
            return;
        }
        executerAction(() -> {
            var nouveau = livraison.actualiserSuivi(s.expeditionId());
            return nouveau.map(n -> "Nouvel événement : " + n + ".").orElse("Rien de nouveau pour ce colis.");
        });
    }

    private void executerAction(java.util.concurrent.Callable<String> travail) {
        Ui.message(statut, "", true);
        Ui.executer(travail, m -> {
            Ui.message(statut, m, true);
            transporteur.setText("");
            numero.setText("");
            rafraichir();
        }, m -> Ui.message(statut, m, false));
    }

    private static String libelle(sn.isep.marche.modele.StatutSousCommande s) {
        return switch (s) {
            case EN_ATTENTE -> "En attente";
            case PAYEE -> "Payée";
            case EN_PREPARATION -> "En préparation";
            case EXPEDIEE -> "Expédiée";
            case LIVREE -> "Livrée";
            case ANNULEE -> "Annulée";
        };
    }

    private static String libelle(sn.isep.marche.modele.StatutSuivi s) {
        return switch (s) {
            case PREPAREE -> "Préparée";
            case EXPEDIEE -> "Expédiée";
            case EN_TRANSIT -> "En transit";
            case LIVREE -> "Livrée";
            case ECHEC -> "Échec de livraison";
        };
    }

    private static final class Modele extends AbstractTableModel {
        private List<SousCommandeVue> lignes = List.of();

        void remplacer(List<SousCommandeVue> l) {
            lignes = l;
            fireTableDataChanged();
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
            SousCommandeVue s = lignes.get(l);
            return switch (c) {
                case 0 -> s.id();
                case 1 -> Ui.date(s.dateCommande());
                case 2 -> s.client();
                case 3 -> Ui.fcfa(s.total());
                case 4 -> libelle(s.statut());
                case 5 -> s.transporteur() == null ? "" : s.transporteur();
                case 6 -> s.numeroSuivi() == null ? "" : s.numeroSuivi();
                default -> s.dernierSuivi() == null ? "" : libelle(s.dernierSuivi());
            };
        }
    }
}
