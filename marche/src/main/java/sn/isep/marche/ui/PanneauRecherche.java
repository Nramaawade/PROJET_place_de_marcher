package sn.isep.marche.ui;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Emplacement de l'écran de recherche à facettes (EF-30), construit à l'étape suivante. */
public class PanneauRecherche extends JPanel implements Ecran {
    public PanneauRecherche() {
        super(new BorderLayout());
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        add(Ui.titre("Rechercher un produit"), BorderLayout.NORTH);
        add(new JLabel("L'écran de recherche à facettes arrive à l'étape suivante."), BorderLayout.CENTER);
    }

    @Override
    public void rafraichir() {
        // rien à charger pour l'instant
    }
}
