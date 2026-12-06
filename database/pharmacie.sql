-- =====================================================================
-- Projet Spring Boot : Gestion d'une pharmacie (INPTIC, Licence 2)
-- Script de creation de la base + jeu de donnees de demonstration
-- MySQL 8. Les comptes utilisateurs (admin, pharmacien, vendeur) sont crees
-- par l'application au premier demarrage (mots de passe chiffres en BCrypt).
-- =====================================================================
CREATE DATABASE IF NOT EXISTS pharmacie CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pharmacie;

CREATE TABLE IF NOT EXISTS utilisateur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nom_complet VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    actif BIT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS medicament (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dci VARCHAR(255) NOT NULL,
    nom VARCHAR(255) NOT NULL,
    forme VARCHAR(50) NOT NULL,
    prix DECIMAL(12,2) NOT NULL,
    stock_minimum INT NOT NULL,
    sur_ordonnance BIT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(50) NOT NULL,
    medicament_id BIGINT NOT NULL,
    date_peremption DATE NOT NULL,
    quantite INT NOT NULL,
    CONSTRAINT fk_lot_medicament FOREIGN KEY (medicament_id) REFERENCES medicament(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fournisseur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    telephone VARCHAR(255),
    email VARCHAR(255),
    adresse VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ordonnance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(50) NOT NULL UNIQUE,
    patient VARCHAR(255) NOT NULL,
    medecin VARCHAR(255) NOT NULL,
    date_ordonnance DATE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS vente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    date_vente DATETIME(6) NOT NULL,
    vendeur_id BIGINT NOT NULL,
    numero_ordonnance VARCHAR(50),
    total DECIMAL(14,2) NOT NULL,
    CONSTRAINT fk_vente_vendeur FOREIGN KEY (vendeur_id) REFERENCES utilisateur(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ligne_vente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vente_id BIGINT NOT NULL,
    medicament_id BIGINT NOT NULL,
    lot_id BIGINT NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_lv_vente FOREIGN KEY (vente_id) REFERENCES vente(id),
    CONSTRAINT fk_lv_medicament FOREIGN KEY (medicament_id) REFERENCES medicament(id),
    CONSTRAINT fk_lv_lot FOREIGN KEY (lot_id) REFERENCES lot(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS approvisionnement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fournisseur_id BIGINT NOT NULL,
    medicament_id BIGINT NOT NULL,
    numero_lot VARCHAR(50) NOT NULL,
    quantite INT NOT NULL,
    date_peremption DATE NOT NULL,
    date_approvisionnement DATE NOT NULL,
    CONSTRAINT fk_appro_fournisseur FOREIGN KEY (fournisseur_id) REFERENCES fournisseur(id),
    CONSTRAINT fk_appro_medicament FOREIGN KEY (medicament_id) REFERENCES medicament(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS journal_action (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilisateur VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL,
    details VARCHAR(500),
    date_action DATETIME(6) NOT NULL
) ENGINE=InnoDB;

-- ----------------------- Donnees de demonstration -----------------------
INSERT INTO fournisseur (nom, telephone, email, adresse) VALUES
 ('Gabon Pharma Distribution', '011 70 12 34', 'contact@gabonpharma.example', 'Libreville, Owendo'),
 ('Sante Plus Import', '011 74 56 78', 'commandes@santeplus.example', 'Port-Gentil'),
 ('Pharmacie Centrale du Gabon', '011 72 90 10', 'pcg@example.ga', 'Libreville, Louis');

INSERT INTO medicament (dci, nom, forme, prix, stock_minimum, sur_ordonnance) VALUES
 ('Paracetamol', 'Doliprane 500 mg', 'comprime', 1000, 30, 0),
 ('Ibuprofene', 'Advil 200 mg', 'comprime', 1500, 20, 0),
 ('Amoxicilline', 'Clamoxyl 1 g', 'gelule', 3500, 15, 1),
 ('Artemether/Lumefantrine', 'Coartem 20/120', 'comprime', 4500, 20, 1),
 ('Metformine', 'Glucophage 850 mg', 'comprime', 2800, 10, 1),
 ('Salbutamol', 'Ventoline spray', 'spray', 3200, 8, 1),
 ('Vitamine C', 'Laroscorbine 500 mg', 'comprime', 2000, 15, 0),
 ('Sels de rehydratation orale', 'Adiaril', 'sachet', 500, 40, 0);

-- Lots (dates relatives a aujourd'hui pour tester FEFO, alertes et peremption)
INSERT INTO lot (numero, medicament_id, date_peremption, quantite) VALUES
 ('PARA-A01', 1, DATE_ADD(CURDATE(), INTERVAL 20 DAY), 40),
 ('PARA-B02', 1, DATE_ADD(CURDATE(), INTERVAL 400 DAY), 120),
 ('IBU-A01', 2, DATE_ADD(CURDATE(), INTERVAL 300 DAY), 60),
 ('AMOX-A01', 3, DATE_ADD(CURDATE(), INTERVAL 200 DAY), 45),
 ('AMOX-OLD', 3, DATE_SUB(CURDATE(), INTERVAL 15 DAY), 10),
 ('COART-A01', 4, DATE_ADD(CURDATE(), INTERVAL 500 DAY), 80),
 ('METF-A01', 5, DATE_ADD(CURDATE(), INTERVAL 25 DAY), 6),
 ('VENT-A01', 6, DATE_ADD(CURDATE(), INTERVAL 150 DAY), 12),
 ('VITC-A01', 7, DATE_ADD(CURDATE(), INTERVAL 250 DAY), 70),
 ('ADIA-A01', 8, DATE_ADD(CURDATE(), INTERVAL 600 DAY), 25);

INSERT INTO ordonnance (numero, patient, medecin, date_ordonnance) VALUES
 ('ORD-2025-001', 'Brice Nzamba', 'Dr Ondo Mintsa', CURDATE()),
 ('ORD-2025-002', 'Sylvie Moukagni', 'Dr Essono', CURDATE()),
 ('ORD-2025-003', 'Patrick Ndong', 'Dr Ondo Mintsa', DATE_SUB(CURDATE(), INTERVAL 2 DAY));

INSERT INTO approvisionnement (fournisseur_id, medicament_id, numero_lot, quantite, date_peremption, date_approvisionnement) VALUES
 (1, 1, 'PARA-B02', 120, DATE_ADD(CURDATE(), INTERVAL 400 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
 (2, 4, 'COART-A01', 80, DATE_ADD(CURDATE(), INTERVAL 500 DAY), DATE_SUB(CURDATE(), INTERVAL 7 DAY));
-- Resultat attendu dans l'application :
--  * Metformine : stock 6 <= minimum 10 -> alerte de stock
--  * Lot METF-A01 et PARA-A01 : peremption < 30 jours -> alerte de peremption
--  * Lot AMOX-OLD : perime -> non vendable (regle R1)
