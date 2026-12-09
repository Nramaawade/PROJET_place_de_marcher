package sn.isep.marche.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import sn.isep.marche.dao.AvisDao;
import sn.isep.marche.dao.AvisDaoJdbc;
import sn.isep.marche.dao.ExpeditionDao;
import sn.isep.marche.dao.ExpeditionDaoJdbc;
import sn.isep.marche.dao.LivraisonDao;
import sn.isep.marche.dao.LivraisonDaoJdbc;
import sn.isep.marche.modele.EvenementSuivi;
import sn.isep.marche.modele.Expedition;
import sn.isep.marche.modele.Role;
import sn.isep.marche.modele.StatutSousCommande;
import sn.isep.marche.modele.StatutSuivi;
import sn.isep.marche.modele.SuiviColis;
import sn.isep.marche.util.ConnexionBD;

/** Livraison et suivi : EF-25 à EF-28, RG-12, RG-13, RG-14. */
public class LivraisonService {

    private final LivraisonDao livraisonDao;
    private final ExpeditionDao expeditionDao;
    private final AvisDao avisDao;
    private final Transporteur transporteur;
    private final Clock horloge;

    public LivraisonService() {
        this(new LivraisonDaoJdbc(), new ExpeditionDaoJdbc(), new AvisDaoJdbc(),
                new TransporteurSimule(), Clock.systemDefaultZone());
    }

    public LivraisonService(LivraisonDao l, ExpeditionDao e, AvisDao a, Transporteur t, Clock h) {
        this.livraisonDao = l;
        this.expeditionDao = e;
        this.avisDao = a;
        this.transporteur = t;
        this.horloge = h;
    }

    // ---------- règles pures (testées sans base) ----------

    /** RG-13 : une seule transition possible à chaque étape. */
    public static void verifierTransition(StatutSousCommande actuel, StatutSousCommande cible) throws MetierException {
        if (!actuel.peutPasserA(cible)) {
            throw new MetierException("Transition interdite : " + actuel + " -> " + cible + ".");
        }
    }

    /** RG-12 : la commande est livrée quand toutes ses sous-commandes le sont. */
    public static boolean commandeLivree(List<StatutSousCommande> statuts) {
        return !statuts.isEmpty() && statuts.stream().allMatch(s -> s == StatutSousCommande.LIVREE);
    }

    /** Statut de sous-commande déduit d'un événement de suivi ; vide si l'événement ne change rien. */
    public static Optional<StatutSousCommande> statutApresEvenement(StatutSuivi evenement) {
        return switch (evenement) {
            case EXPEDIEE -> Optional.of(StatutSousCommande.EXPEDIEE);
            case LIVREE -> Optional.of(StatutSousCommande.LIVREE);
            default -> Optional.empty();
        };
    }

    public static void validerExpedition(String transporteur, String numeroSuivi) throws MetierException {
        if (transporteur == null || transporteur.isBlank() || transporteur.length() > 100) {
            throw new MetierException("Le transporteur est obligatoire (100 caractères maximum).");
        }
        if (numeroSuivi == null || numeroSuivi.isBlank() || numeroSuivi.length() > 100) {
            throw new MetierException("Le numéro de suivi est obligatoire (100 caractères maximum).");
        }
    }

    public static void validerAvis(int note, String commentaire) throws MetierException {
        if (note < 1 || note > 5) {
            throw new MetierException("La note doit être comprise entre 1 et 5.");
        }
        if (commentaire != null && commentaire.length() > 1000) {
            throw new MetierException("Le commentaire est limité à 1000 caractères.");
        }
    }

    /** RG-14 : seul l'acheteur peut noter, et seulement après livraison. */
    public static void verifierAvisPossible(long clientLigne, long clientConnecte, StatutSousCommande statut)
            throws MetierException {
        if (clientLigne != clientConnecte) {
            throw new MetierException("Cette ligne de commande n'est pas la vôtre.");
        }
        if (statut != StatutSousCommande.LIVREE) {
            throw new MetierException("Vous pourrez donner votre avis une fois la commande livrée.");
        }
    }

    // ---------- opérations ----------

    /** Le vendeur commence la préparation : PAYEE -> EN_PREPARATION. */
    public void commencerPreparation(long sousCommandeId) throws MetierException, SQLException {
        Session.exiger(Role.VENDEUR);
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                LivraisonDao.InfoSousCommande sc = verrouillerDuVendeur(c, sousCommandeId);
                verifierTransition(sc.statut(), StatutSousCommande.EN_PREPARATION);
                livraisonDao.changerStatut(c, sousCommandeId, StatutSousCommande.EN_PREPARATION);
                c.commit();
            } catch (MetierException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** EF-25 : enregistre le colis ; la sous-commande doit être EN_PREPARATION. */
    public long creerExpedition(long sousCommandeId, String nomTransporteur, String numeroSuivi)
            throws MetierException, SQLException {
        Session.exiger(Role.VENDEUR);
        validerExpedition(nomTransporteur, numeroSuivi);
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                LivraisonDao.InfoSousCommande sc = verrouillerDuVendeur(c, sousCommandeId);
                if (sc.statut() != StatutSousCommande.EN_PREPARATION) {
                    throw new MetierException("L'expédition n'est possible que pour une sous-commande en préparation.");
                }
                if (expeditionDao.trouverParSousCommande(c, sousCommandeId).isPresent()) {
                    throw new MetierException("Cette sous-commande a déjà une expédition.");
                }
                long id;
                try {
                    id = expeditionDao.creer(c, new Expedition(0, sousCommandeId, nomTransporteur.trim(),
                            numeroSuivi.trim()));
                } catch (SQLIntegrityConstraintViolationException e) {
                    throw new MetierException("Ce numéro de suivi est déjà utilisé.");
                }
                expeditionDao.ajouterEvenement(c, id, StatutSuivi.PREPAREE, LocalDateTime.now(horloge));
                c.commit();
                return id;
            } catch (MetierException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * EF-26 : interroge le transporteur et enregistre le nouvel événement. Si le colis est livré
     * et que toutes les sous-commandes de la commande le sont, la commande passe LIVREE (RG-12).
     * @return le nouvel événement, ou vide s'il n'y a rien de nouveau.
     */
    public Optional<StatutSuivi> actualiserSuivi(long expeditionId) throws MetierException, SQLException {
        Session.exiger(Role.VENDEUR);
        try (Connection c = ConnexionBD.ouvrir()) {
            c.setAutoCommit(false);
            try {
                Expedition ex = expeditionDao.trouverParId(c, expeditionId)
                        .orElseThrow(() -> new MetierException("L'expédition n'existe pas."));
                LivraisonDao.InfoSousCommande sc = verrouillerDuVendeur(c, ex.sousCommandeId());
                List<EvenementSuivi> histo = expeditionDao.evenements(c, expeditionId);
                StatutSuivi dernier = histo.isEmpty() ? null : histo.get(histo.size() - 1).statut();
                if (dernier != null && dernier.estFinal()) {
                    c.commit();
                    return Optional.empty();
                }
                Optional<StatutSuivi> nouveau = transporteur.prochainStatut(ex.numeroSuivi(), dernier);
                if (nouveau.isPresent()) {
                    expeditionDao.ajouterEvenement(c, expeditionId, nouveau.get(), LocalDateTime.now(horloge));
                    Optional<StatutSousCommande> cible = statutApresEvenement(nouveau.get());
                    if (cible.isPresent()) {
                        verifierTransition(sc.statut(), cible.get());
                        livraisonDao.changerStatut(c, sc.id(), cible.get());
                        if (cible.get() == StatutSousCommande.LIVREE
                                && commandeLivree(livraisonDao.statutsDeLaCommande(c, sc.commandeId()))) {
                            livraisonDao.marquerCommandeLivree(c, sc.commandeId());
                        }
                    }
                }
                c.commit();
                return nouveau;
            } catch (MetierException | SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** EF-27 : suivi d'un colis, pour son acheteur, son vendeur ou l'administrateur (RG-15). */
    public Optional<SuiviColis> suivi(long sousCommandeId) throws MetierException, SQLException {
        try (Connection c = ConnexionBD.ouvrir()) {
            LivraisonDao.InfoSousCommande sc = livraisonDao.infoSousCommande(c, sousCommandeId, false)
                    .orElseThrow(() -> new MetierException("La sous-commande n'existe pas."));
            boolean autorise = Session.aLeRole(Role.ADMIN)
                    || sc.clientId() == Session.utilisateurId()
                    || sc.vendeurId() == Session.utilisateurId();
            if (!autorise) {
                throw new MetierException("Vous n'avez pas accès à ce suivi.");
            }
            return expeditionDao.trouverParSousCommande(c, sousCommandeId)
                    .map(e -> {
                        try {
                            return new SuiviColis(e, expeditionDao.evenements(c, e.id()));
                        } catch (SQLException ex) {
                            throw new IllegalStateException(ex);
                        }
                    });
        }
    }

    /** EF-28 / RG-14 : un avis par ligne, par l'acheteur, après livraison. */
    public long laisserAvis(long ligneCommandeId, int note, String commentaire) throws MetierException, SQLException {
        Session.exiger(Role.CLIENT);
        validerAvis(note, commentaire);
        try (Connection c = ConnexionBD.ouvrir()) {
            AvisDao.InfoLigne l = avisDao.infoLigne(c, ligneCommandeId)
                    .orElseThrow(() -> new MetierException("La ligne de commande n'existe pas."));
            verifierAvisPossible(l.clientId(), Session.utilisateurId(), l.statutSousCommande());
            try {
                return avisDao.creer(c, ligneCommandeId, note,
                        commentaire == null || commentaire.isBlank() ? null : commentaire.trim());
            } catch (SQLIntegrityConstraintViolationException e) {
                throw new MetierException("Vous avez déjà donné votre avis sur cet article.");
            }
        }
    }

    private LivraisonDao.InfoSousCommande verrouillerDuVendeur(Connection c, long sousCommandeId)
            throws MetierException, SQLException {
        LivraisonDao.InfoSousCommande sc = livraisonDao.infoSousCommande(c, sousCommandeId, true)
                .orElseThrow(() -> new MetierException("La sous-commande n'existe pas."));
        if (sc.vendeurId() != Session.utilisateurId()) {
            throw new MetierException("Cette sous-commande ne concerne pas votre boutique.");
        }
        return sc;
    }
}

