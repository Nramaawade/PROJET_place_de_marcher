package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumSet;
import java.util.Set;

import sn.isep.marche.modele.Role;

public class RoleDaoJdbc implements RoleDao {
    @Override
    public Set<Role> rolesDe(Connection c, long utilisateurId) throws SQLException {
        Set<Role> roles = EnumSet.noneOf(Role.class);
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT role FROM utilisateur_role WHERE utilisateur_id = ?")) {
            ps.setLong(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    roles.add(Role.valueOf(rs.getString("role")));
                }
            }
        }
        return roles;
    }
}
