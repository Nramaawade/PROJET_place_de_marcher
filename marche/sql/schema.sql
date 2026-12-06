DROP DATABASE IF EXISTS marche;  
CREATE DATABASE marche CHARACTER SET utf8mb4;
USE marche;

CREATE TABLE utilisateur (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  telephone VARCHAR(30),
  mot_de_passe_hache VARCHAR(255) NOT NULL,
  sel VARCHAR(64) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE utilisateur_role (
  utilisateur_id BIGINT NOT NULL,
  role ENUM('CLIENT','VENDEUR','ADMIN') NOT NULL,
  PRIMARY KEY (utilisateur_id, role),
  FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE adresse (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id BIGINT NOT NULL,
  rue VARCHAR(200) NOT NULL,
  ville VARCHAR(100) NOT NULL,
  par_defaut BOOLEAN NOT NULL DEFAULT FALSE,
  FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE boutique (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id BIGINT NOT NULL UNIQUE,
  nom VARCHAR(100) NOT NULL UNIQUE,
  description TEXT,
  coordonnees_reversement VARCHAR(200) NOT NULL,
  statut ENUM('EN_ATTENTE','VALIDEE','SUSPENDUE') NOT NULL DEFAULT 'EN_ATTENTE',
  taux_commission DECIMAL(5,4) NULL,
  date_demande DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
) ENGINE=InnoDB;

CREATE TABLE categorie (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  parent_id BIGINT NULL,
  nom VARCHAR(100) NOT NULL,
  taux_commission DECIMAL(5,4) NULL,
  FOREIGN KEY (parent_id) REFERENCES categorie(id)
) ENGINE=InnoDB;

CREATE TABLE produit (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  categorie_id BIGINT NOT NULL,
  nom VARCHAR(150) NOT NULL,
  description TEXT,
  marque VARCHAR(100),
  date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (categorie_id) REFERENCES categorie(id)
) ENGINE=InnoDB;

CREATE TABLE attribut (
  produit_id BIGINT NOT NULL,
  nom VARCHAR(50) NOT NULL,
  valeur VARCHAR(100) NOT NULL,
  PRIMARY KEY (produit_id, nom, valeur),
  FOREIGN KEY (produit_id) REFERENCES produit(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE offre (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  boutique_id BIGINT NOT NULL,
  produit_id BIGINT NOT NULL,
  prix DECIMAL(12,2) NOT NULL,
  etat ENUM('NEUF','OCCASION') NOT NULL,
  stock_physique INT NOT NULL DEFAULT 0,
  stock_reserve INT NOT NULL DEFAULT 0,
  seuil_alerte INT NOT NULL DEFAULT 0,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  version INT NOT NULL DEFAULT 0,
  UNIQUE (boutique_id, produit_id, etat),
  CHECK (prix > 0),
  CHECK (stock_reserve >= 0 AND stock_physique >= stock_reserve),
  FOREIGN KEY (boutique_id) REFERENCES boutique(id),
  FOREIGN KEY (produit_id) REFERENCES produit(id)
) ENGINE=InnoDB;

CREATE TABLE mouvement_stock (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  offre_id BIGINT NOT NULL,
  type ENUM('ENTREE','SORTIE','RESERVATION','LIBERATION','AJUSTEMENT') NOT NULL,
  quantite INT NOT NULL,
  date_mouvement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (offre_id) REFERENCES offre(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE panier (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id BIGINT NOT NULL UNIQUE,
  FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE ligne_panier (
  panier_id BIGINT NOT NULL,
  offre_id BIGINT NOT NULL,
  quantite INT NOT NULL,
  PRIMARY KEY (panier_id, offre_id),
  CHECK (quantite > 0),
  FOREIGN KEY (panier_id) REFERENCES panier(id) ON DELETE CASCADE,
  FOREIGN KEY (offre_id) REFERENCES offre(id)
) ENGINE=InnoDB;

CREATE TABLE commande (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id BIGINT NOT NULL,
  date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  statut ENUM('EN_ATTENTE','PAYEE','LIVREE','ANNULEE','EXPIREE') NOT NULL DEFAULT 'EN_ATTENTE',
  adresse_livraison VARCHAR(300) NOT NULL,
  FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
  INDEX idx_commande_statut (statut, date_creation)
) ENGINE=InnoDB;

CREATE TABLE sous_commande (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  commande_id BIGINT NOT NULL,
  boutique_id BIGINT NOT NULL,
  statut ENUM('EN_ATTENTE','PAYEE','EN_PREPARATION','EXPEDIEE','LIVREE','ANNULEE') NOT NULL DEFAULT 'EN_ATTENTE',
  UNIQUE (commande_id, boutique_id),
  FOREIGN KEY (commande_id) REFERENCES commande(id) ON DELETE CASCADE,
  FOREIGN KEY (boutique_id) REFERENCES boutique(id)
) ENGINE=InnoDB;

CREATE TABLE ligne_commande (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  sous_commande_id BIGINT NOT NULL,
  offre_id BIGINT NOT NULL,
  quantite INT NOT NULL,
  prix_unitaire DECIMAL(12,2) NOT NULL,
  taux_commission DECIMAL(5,4) NOT NULL,
  CHECK (quantite > 0),
  FOREIGN KEY (sous_commande_id) REFERENCES sous_commande(id) ON DELETE CASCADE,
  FOREIGN KEY (offre_id) REFERENCES offre(id)
) ENGINE=InnoDB;

CREATE TABLE paiement (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  commande_id BIGINT NOT NULL,
  id_transaction VARCHAR(100) NOT NULL UNIQUE,
  montant DECIMAL(12,2) NOT NULL,
  statut ENUM('EN_COURS','REUSSI','ECHOUE','REMBOURSE') NOT NULL,
  date_paiement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (commande_id) REFERENCES commande(id)
) ENGINE=InnoDB;

CREATE TABLE expedition (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  sous_commande_id BIGINT NOT NULL UNIQUE,
  transporteur VARCHAR(100) NOT NULL,
  numero_suivi VARCHAR(100) NOT NULL UNIQUE,
  FOREIGN KEY (sous_commande_id) REFERENCES sous_commande(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE evenement_suivi (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  expedition_id BIGINT NOT NULL,
  statut ENUM('PREPAREE','EXPEDIEE','EN_TRANSIT','LIVREE','ECHEC') NOT NULL,
  date_evenement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (expedition_id) REFERENCES expedition(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE avis (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  ligne_commande_id BIGINT NOT NULL UNIQUE,
  note INT NOT NULL,
  commentaire TEXT,
  date_avis DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CHECK (note BETWEEN 1 AND 5),
  FOREIGN KEY (ligne_commande_id) REFERENCES ligne_commande(id)
) ENGINE=InnoDB;
SHOW TABLES;