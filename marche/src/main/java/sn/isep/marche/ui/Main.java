package sn.isep.marche.ui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Toute l'interface Swing se crée sur le thread graphique
        SwingUtilities.invokeLater(() -> {
            JFrame fenetre = new JFrame("Place de marché");
            fenetre.setSize(900, 600);
            fenetre.setLocationRelativeTo(null);
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setVisible(true);
        });
    }
}
