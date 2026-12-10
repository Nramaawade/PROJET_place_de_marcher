package sn.isep.marche.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import sn.isep.marche.dao.TableauBordDao;
import sn.isep.marche.dao.TableauBordDaoJdbc;
import sn.isep.marche.modele.ReleveVendeur;
import sn.isep.marche.modele.Role;
import sn.isep.marche.modele.TableauBordAdmin;
import sn.isep.marche.modele.TableauBordVendeur;
import sn.isep.marche.util.ConnexionBD;

/** Tableaux de bord (EF-31). Le vendeur ne voit que ses chiffres ; l'administrateur voit la plateforme (RG-15). */
public class TableauBordService {
    private final TableauBordDao dao = new TableauBordDaoJdbc();
    private final CommissionService commissions = new CommissionService();

    public TableauBordVendeur pourLeVendeur(long boutiqueId) throws MetierException, SQLException {
        Session.exiger(Role.VENDEUR);
        LocalDate auj = LocalDate.now();
        ReleveVendeur r = commissions.releve(boutiqueId, SaisieDate.debutDuMois(auj), SaisieDate.finDuMois(auj));
        try (Connection c = ConnexionBD.ouvrir()) {
            return new TableauBordVendeur(dao.sousCommandesATraiter(c, Session.utilisateurId()),
                    dao.offresSousLeSeuil(c, Session.utilisateurId()), r.chiffreAffaires(), r.netAReverser());
        }
    }

    public TableauBordAdmin pourLAdmin() throws MetierException, SQLException {
        Session.exiger(Role.ADMIN);
        LocalDate auj = LocalDate.now();
        ReleveVendeur r = commissions.commissionsPercues(SaisieDate.debutDuMois(auj), SaisieDate.finDuMois(auj));
        try (Connection c = ConnexionBD.ouvrir()) {
            return new TableauBordAdmin(dao.boutiquesParStatut(c, "EN_ATTENTE"), dao.boutiquesParStatut(c, "VALIDEE"),
                    r.chiffreAffaires(), r.commissions());
        }
    }
}
