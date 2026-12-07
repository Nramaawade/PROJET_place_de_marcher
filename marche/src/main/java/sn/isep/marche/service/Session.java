package sn.isep.marche.service;

import java.util.EnumSet;
import java.util.Set;

import sn.isep.marche.modele.Role;
import sn.isep.marche.modele.Utilisateur;

/**
 * L'utilisateur connecté et ses rôles, conservés pour toute l'application.
 * Les services appellent exiger(...) avant chaque action réservée.
 */
public final class Session {
    private static Utilisateur utilisateur;
    private static Set<Role> roles = EnumSet.noneOf(Role.class);

    private Session() { }

    public static synchronized void ouvrir(Utilisateur u, Set<Role> rolesDeLUtilisateur) {
        utilisateur = u;
        roles = rolesDeLUtilisateur.isEmpty() ? EnumSet.noneOf(Role.class) : EnumSet.copyOf(rolesDeLUtilisateur);
    }

    public static synchronized void fermer() {
        utilisateur = null;
        roles = EnumSet.noneOf(Role.class);
    }

    public static synchronized boolean estConnecte() {
        return utilisateur != null;
    }

    public static synchronized Utilisateur utilisateur() {
        return utilisateur;
    }

    public static synchronized long utilisateurId() throws MetierException {
        if (utilisateur == null) {
            throw new MetierException("Vous devez vous connecter.");
        }
        return utilisateur.getId();
    }

    public static synchronized boolean aLeRole(Role r) {
        return roles.contains(r);
    }

    /** Refuse l'action si personne n'est connecté ou si le rôle manque. */
    public static synchronized void exiger(Role r) throws MetierException {
        if (utilisateur == null) {
            throw new MetierException("Vous devez vous connecter.");
        }
        if (!roles.contains(r)) {
            throw new MetierException("Action réservée au rôle " + r.name() + ".");
        }
    }
}

