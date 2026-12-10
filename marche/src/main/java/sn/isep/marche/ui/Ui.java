package sn.isep.marche.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

import sn.isep.marche.service.MetierException;

/** Charte graphique commune, formats d'affichage et exécution hors du thread graphique. */
public final class Ui {
    public static final Color VERT = new Color(0x0F4C4A);
    public static final Color OR = new Color(0xC98A1B);
    public static final Color FOND = new Color(0xF4F7F7);
    public static final Color ERREUR = new Color(0xB3261E);
    public static final Color SUCCES = new Color(0x1B6E3C);
    public static final Font POLICE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font POLICE_GRAS = new Font("SansSerif", Font.BOLD, 13);
    public static final Font TITRE = new Font("SansSerif", Font.BOLD, 20);

    private static final DecimalFormat FCFA;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    static {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.FRANCE);
        s.setGroupingSeparator(' ');
        FCFA = new DecimalFormat("#,##0", s);
    }

    private Ui() { }

    /** Montant affiché comme « 12 500 FCFA ». */
    public static String fcfa(BigDecimal montant) {
        return montant == null ? "" : FCFA.format(montant) + " FCFA";
    }

    /** Date affichée au format jj/mm/aaaa. */
    public static String date(LocalDateTime d) {
        return d == null ? "" : DATE.format(d);
    }

    public static void installerStyle() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // on garde le style par défaut
        }
        UIManager.put("Button.font", POLICE);
        UIManager.put("Label.font", POLICE);
        UIManager.put("TextField.font", POLICE);
        UIManager.put("PasswordField.font", POLICE);
        UIManager.put("ComboBox.font", POLICE);
        UIManager.put("Table.font", POLICE);
        UIManager.put("TableHeader.font", POLICE_GRAS);
        UIManager.put("Tree.font", POLICE);
        UIManager.put("TabbedPane.font", POLICE_GRAS);
    }

    public static JButton bouton(String texte) {
        JButton b = new JButton(texte);
        b.setFont(POLICE_GRAS);
        b.setFocusPainted(false);
        return b;
    }

    public static JButton boutonMenu(String texte) {

    JButton b = new JButton(texte);

    // Forcer le style graphique Swing
    b.setUI(new javax.swing.plaf.basic.BasicButtonUI());

    b.setFont(POLICE_GRAS);
    b.setForeground(Color.WHITE);
    b.setBackground(VERT);

    b.setOpaque(true);
    b.setContentAreaFilled(true);
    b.setBorderPainted(false);
    b.setFocusPainted(false);

    b.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
    b.setHorizontalAlignment(JButton.LEFT);
    b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    return b;
}

    public static JLabel titre(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(TITRE);
        l.setForeground(VERT);
        return l;
    }

    /** Étiquette rouge, affichée à côté d'un champ, vide tant qu'il n'y a pas d'erreur. */
    public static JLabel erreur() {
        JLabel l = new JLabel(" ");
        l.setForeground(ERREUR);
        l.setFont(POLICE);
        return l;
    }

    public static void message(JLabel l, String texte, boolean succes) {
        l.setForeground(succes ? SUCCES : ERREUR);
        l.setText(texte == null || texte.isEmpty() ? " " : texte);
    }

    public static String messageErreur(Throwable t) {
        if (t instanceof MetierException) {
            return t.getMessage();
        }
        if (t instanceof SQLException) {
            return "Erreur de base de données : " + t.getMessage();
        }
        return "Erreur inattendue : " + t.getMessage();
    }

    /** Exécute le travail hors du thread graphique, puis rend la main à l'écran (jamais de gel). */
    public static <T> void executer(Callable<T> travail, Consumer<T> succes, Consumer<String> echec) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return travail.call();
            }

            @Override
            protected void done() {
                try {
                    succes.accept(get());
                } catch (ExecutionException e) {
                    echec.accept(messageErreur(e.getCause()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    public static <T> void executer(Component parent, Callable<T> travail, Consumer<T> succes) {
        executer(travail, succes, m -> JOptionPane.showMessageDialog(parent, m, "Erreur", JOptionPane.ERROR_MESSAGE));
    }

    public static boolean confirmer(Component parent, String question) {
        return JOptionPane.showConfirmDialog(parent, question, "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
