package sn.isep.marche.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConnexionBD {
    private ConnexionBD() { }

    public static Connection ouvrir() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = ConnexionBD.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new IllegalStateException("Fichier config.properties introuvable");
            }
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de config.properties impossible", e);
        }
        return DriverManager.getConnection(
                p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
    }

    // Test rapide de la connexion
    public static void main(String[] args) throws SQLException {
        try (Connection c = ouvrir()) {
            System.out.println("Connexion réussie !");
        }
    }
}
