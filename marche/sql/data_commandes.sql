-- Commandes d'essai pour le relevé vendeur. À exécuter APRES schema.sql et data.sql.
-- Résultats attendus pour décembre 2026 :
--   Awa Sacs (boutique 1)           : CA 42 000, commissions 4 200, net 37 800
--   Moussa Chaussures (boutique 2)  :  CA 8 000, commissions   640, net  7 360
--   Plateforme                       : commissions 4 840
-- La commande 2 (non payée) et la commande 3 (remboursée) ne comptent pas.
USE marche;
SET NAMES utf8mb4;

INSERT INTO commande (id, utilisateur_id, date_creation, statut, adresse_livraison) VALUES
  (1, 4, '2026-12-03 10:00:00', 'PAYEE', 'Rue 10, Médina, Dakar'),
  (2, 4, '2026-12-04 09:00:00', 'EN_ATTENTE', 'Rue 10, Médina, Dakar'),
  (3, 4, '2026-12-05 15:00:00', 'ANNULEE', 'Rue 10, Médina, Dakar');

INSERT INTO sous_commande (id, commande_id, boutique_id, statut) VALUES
  (1, 1, 1, 'PAYEE'),
  (2, 1, 2, 'PAYEE'),
  (3, 2, 1, 'EN_ATTENTE'),
  (4, 3, 2, 'ANNULEE');

INSERT INTO ligne_commande (id, sous_commande_id, offre_id, quantite, prix_unitaire, taux_commission) VALUES
  (1, 1, 1, 2, 15000.0, 0.1),
  (2, 1, 2, 1, 12000.0, 0.1),
  (3, 2, 4, 1, 8000.0, 0.08),
  (4, 3, 1, 1, 15000.0, 0.1),
  (5, 4, 4, 1, 8000.0, 0.08);

INSERT INTO paiement (id, commande_id, id_transaction, montant, statut, date_paiement) VALUES
  (1, 1, 'TEST-0001', 50000.0, 'REUSSI', '2026-12-03 10:05:00'),
  (2, 3, 'TEST-0003', 8000.0, 'REMBOURSE', '2026-12-05 15:05:00');
