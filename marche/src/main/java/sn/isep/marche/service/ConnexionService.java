package sn.isep.marche.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;
import sn.isep.marche.dao.RoleDao;
import sn.isep.marche.dao.RoleDaoJdbc;
import sn.isep.marche.modele.Role;
import sn.isep.marche.modele.Utilisateur;
import sn.isep.marche.util.ConnexionBD;

/**
 * Connecte un utilisateur et ouvre la session avec ses rôles.
 * Elle s'appuie sur UtilisateurService.seConnecter, sans le modifier.
 */
public class ConnexionService {
    private final UtilisateurService utilisateurService = new UtilisateurService();
    private final RoleDao roleDao = new RoleDaoJdbc();

    public Utilisateur connecter(String email, String motDePasse) throws MetierException, SQLException {
        Utilisateur u;
        try {
            u = utilisateurService.seConnecter(email == null ? null : email.trim().toLowerCase(), motDePasse);
        } catch (IllegalArgumentException e) {
            throw new MetierException(e.getMessage());
        }
        try (Connection c = ConnexionBD.ouvrir()) {
            Set<Role> roles = roleDao.rolesDe(c, u.getId());
            Session.ouvrir(u, roles);
        }
        return u;
    }

    public void deconnecter() {
        Session.fermer();
    }
}

