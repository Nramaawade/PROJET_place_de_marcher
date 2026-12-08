package sn.isep.marche.ui;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.installerStyle();
            new LoginFrame().setVisible(true);
        });
    }
}

