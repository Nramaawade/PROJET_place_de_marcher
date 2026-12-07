-- Données d'essai. À exécuter APRES schema.sql.
-- Mot de passe de tous les comptes : Motdepasse1
USE marche;
SET NAMES utf8mb4;

INSERT INTO utilisateur (id, nom, email, telephone, mot_de_passe_hache, sel) VALUES
  (1, 'Administrateur', 'admin@marche.sn', '770000001', 'tvy1D4VOBrsGlDnZsbQ/q9qLQjOVzU5p8LEqVzHeEXU=', 'jfdiYmXw4x+PI8jrXpmZZA=='),
  (2, 'Awa Diop', 'awa@marche.sn', '770000002', 'P940QD3cmXFl4gTIzElUw1f1jsE4MrF443avopXHwug=', 'JpSv4014AjVKGhW4ijX7og=='),
  (3, 'Moussa Ndiaye', 'moussa@marche.sn', '770000003', '9EBWTD3MCP3sHx4bnDgOpQ/s0lWOoMYO054BUMMh0eQ=', '/hCvsQRywhqkF7GPv/rQ5g=='),
  (4, 'Fatou Sow', 'fatou@marche.sn', '770000004', '8CvMULEqlLSBRv5bylgdNYypAYCSx2yVirNQRnAXtSw=', 'GtmI/PMf4NF8O9QfVofA2Q=='),
  (5, 'Mariama Ba', 'mariama@marche.sn', '770000005', 'Vhr9FnPdpmAuLqd/e2tsrB6lOPdjZYw7BPjUBL/s8Dc=', 'dIqWdeC5vTa3tNYnObjBMg=='),
  (6, 'Ibrahima Fall', 'ibrahima@marche.sn', '770000006', 'G3sqAii/QmnECE3cjV3aGlddYpbo+0f2zU6ny69uGhU=', 'Z0qxSMAC4zuGzL2Pf+mwew==');

INSERT INTO utilisateur_role (utilisateur_id, role) VALUES
  (1, 'ADMIN'),
  (2, 'CLIENT'),
  (2, 'VENDEUR'),
  (3, 'CLIENT'),
  (3, 'VENDEUR'),
  (4, 'CLIENT'),
  (5, 'CLIENT'),
  (5, 'VENDEUR'),
  (6, 'CLIENT'),
  (6, 'VENDEUR');

INSERT INTO adresse (id, utilisateur_id, rue, ville, par_defaut) VALUES
  (1, 4, 'Rue 10, Médina', 'Dakar', TRUE),
  (2, 4, 'Cité Keur Gorgui', 'Dakar', FALSE);

INSERT INTO boutique (id, utilisateur_id, nom, description, coordonnees_reversement, statut, taux_commission) VALUES
  (1, 2, 'Awa Sacs', 'Sacs en cuir et en tissu', 'Wave 77 000 00 02', 'VALIDEE', NULL),
  (2, 3, 'Moussa Chaussures', 'Chaussures pour toute la famille', 'Orange Money 77 000 00 03', 'VALIDEE', 0.08),
  (3, 5, 'Teranga Maison', 'Articles de maison', 'Wave 77 000 00 05', 'VALIDEE', NULL),
  (4, 6, 'Boutique Ibrahima', 'Boutique en attente de validation', 'Wave 77 000 00 06', 'EN_ATTENTE', NULL);

INSERT INTO categorie (id, parent_id, nom, taux_commission) VALUES
  (1, NULL, 'Mode', NULL),
  (2, 1, 'Sacs', NULL),
  (3, 1, 'Chaussures', NULL),
  (4, NULL, 'Maison', 0.05),
  (5, 4, 'Cuisine', NULL);

INSERT INTO produit (id, categorie_id, nom, description, marque) VALUES
  (1, 2, 'Sac à main en cuir', 'Sac à main en cuir véritable, deux poches', 'Kora'),
  (2, 2, 'Sac à dos', 'Sac à dos pour la ville et les études', 'Kora'),
  (3, 3, 'Sandales', 'Sandales légères pour l''été', 'Sahel'),
  (4, 3, 'Baskets', 'Baskets de sport confortables', 'Sahel'),
  (5, 4, 'Théière', 'Théière en métal pour le thé à la menthe', 'Teranga'),
  (6, 5, 'Casserole', 'Casserole en inox avec couvercle', 'Teranga');

INSERT INTO attribut (produit_id, nom, valeur) VALUES
  (1, 'Couleur', 'noir'),
  (1, 'Matière', 'cuir'),
  (2, 'Couleur', 'rouge'),
  (2, 'Taille', 'grand'),
  (3, 'Couleur', 'rouge'),
  (3, 'Taille', '40'),
  (4, 'Couleur', 'bleu'),
  (4, 'Taille', '42'),
  (5, 'Matière', 'métal'),
  (6, 'Matière', 'inox');

INSERT INTO offre (id, boutique_id, produit_id, prix, etat, stock_physique, stock_reserve, seuil_alerte, active) VALUES
  (1, 1, 1, 15000.0, 'NEUF', 20, 0, 3, TRUE),
  (2, 1, 2, 12000.0, 'NEUF', 10, 0, 3, TRUE),
  (3, 1, 2, 7000.0, 'OCCASION', 2, 0, 1, TRUE),
  (4, 2, 3, 8000.0, 'NEUF', 15, 0, 3, TRUE),
  (5, 2, 4, 25000.0, 'NEUF', 3, 3, 2, TRUE),
  (6, 2, 1, 14000.0, 'NEUF', 5, 0, 2, TRUE),
  (7, 2, 3, 4000.0, 'OCCASION', 4, 0, 1, FALSE),
  (8, 3, 5, 6500.0, 'NEUF', 12, 0, 2, TRUE),
  (9, 3, 6, 9000.0, 'NEUF', 8, 0, 2, TRUE);
  SELECT COUNT(*) FROM offre;
