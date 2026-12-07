package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;
import sn.isep.marche.modele.Role;

public interface RoleDao {
    /** Les rôles d'un utilisateur (table utilisateur_role). */
    Set<Role> rolesDe(Connection c, long utilisateurId) throws SQLException;
}
