package sn.isep.marche.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.AbstractTableModel;

import sn.isep.marche.modele.OffreVue;
import sn.isep.marche.modele.ResumeProduit;
import sn.isep.marche.service.OffreVueService;
import sn.isep.marche.service.PanierService;
import sn.isep.marche.service.Session;

public class PanneauOffresProduit extends JDialog {

    private final OffreVueService offreService = new OffreVueService();
    private final PanierService panierService = new PanierService();

    private final ModeleOffres modele = new ModeleOffres();
    private final JTable table = new JTable(modele);

    private final JTextField quantite = new JTextField("1", 5);
    private final JLabel message = Ui.erreur();
    private final JButton ajouter = Ui.bouton("Ajouter au panier");

    public PanneauOffresProduit(Window parent, ResumeProduit produit) {

        super(parent, "Offres disponibles - " + produit.nom(),
                ModalityType.APPLICATION_MODAL);

        setSize(750, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel haut = new JPanel(new BorderLayout());
        haut.setBorder(BorderFactory.createEmptyBorder(12, 12, 5, 12));
        haut.add(Ui.titre("Offres disponibles : " + produit.nom()),
                BorderLayout.NORTH);

        add(haut, BorderLayout.NORTH);

        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bas.add(new JLabel("Quantité :"));
        bas.add(quantite);
        bas.add(ajouter);

        JPanel pied = new JPanel(new BorderLayout());
        pied.setBorder(BorderFactory.createEmptyBorder(5, 12, 12, 12));
        pied.add(message, BorderLayout.NORTH);
        pied.add(bas, BorderLayout.SOUTH);

        add(pied, BorderLayout.SOUTH);

        ajouter.addActionListener(e -> ajouterAuPanier());

        ajouter.setEnabled(false);

        chargerOffres(produit.produitId());
    }

    private void chargerOffres(long produitId) {

        Ui.executer(() -> offreService.listerParProduit(produitId), offres -> {

            modele.remplacer(offres);

            if (offres.isEmpty()) {
                Ui.message(message, "Aucune offre disponible pour ce produit.", false);
            } else {
                Ui.message(message, "Sélectionnez une offre.", true);
                ajouter.setEnabled(true);
            }

        }, m -> Ui.message(message, m, false));
    }

    private void ajouterAuPanier() {

        int ligne = table.getSelectedRow();

        if (ligne < 0) {
            Ui.message(message, "Sélectionnez une offre dans le tableau.", false);
            return;
        }

        int index = table.convertRowIndexToModel(ligne);
        OffreVue offre = modele.get(index);

        int qte;

        try {
            qte = Integer.parseInt(quantite.getText().trim());

            if (qte <= 0) {
                throw new NumberFormatException();
            }

            if (qte > offre.stockDisponible()) {
                Ui.message(message, "Stock insuffisant. Stock disponible : "
                        + offre.stockDisponible(), false);
                return;
            }

        } catch (NumberFormatException e) {
            Ui.message(message, "Saisissez une quantité valide.", false);
            return;
        }

        ajouter.setEnabled(false);

        Ui.executer(() -> {
            panierService.ajouterOffre(
                    Session.utilisateurId(),
                    offre.offreId(),
                    qte
            );
            return Boolean.TRUE;

        }, resultat -> {
            Ui.message(message, "Offre ajoutée au panier !", true);
            ajouter.setEnabled(true);

        }, erreur -> {
            Ui.message(message, erreur, false);
            ajouter.setEnabled(true);
        });
    }

    private static class ModeleOffres extends AbstractTableModel {

        private final String[] colonnes = {
            "Produit", "Marque", "Prix (FCFA)", "État", "Stock disponible"
        };

        private List<OffreVue> lignes = List.of();

        void remplacer(List<OffreVue> offres) {
            lignes = offres;
            fireTableDataChanged();
        }

        OffreVue get(int index) {
            return lignes.get(index);
        }

        @Override
        public int getRowCount() {
            return lignes.size();
        }

        @Override
        public int getColumnCount() {
            return colonnes.length;
        }

        @Override
        public String getColumnName(int colonne) {
            return colonnes[colonne];
        }

        @Override
        public Object getValueAt(int ligne, int colonne) {

            OffreVue offre = lignes.get(ligne);

            return switch (colonne) {
                case 0 -> offre.produit();
                case 1 -> offre.marque() == null ? "" : offre.marque();
                case 2 -> Ui.fcfa(offre.prix());
                case 3 -> offre.etat();
                case 4 -> offre.stockDisponible();
                default -> "";
            };
        }
    }
}
