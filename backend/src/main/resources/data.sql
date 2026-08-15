-- Script d'insertion de données d'échantillon pour l'application VRP

-- Insertion des utilisateurs
INSERT IGNORE INTO utilisateurs (id, nom_utilisateur, mot_de_passe, email, role, est_actif, date_creation) VALUES
(1, 'admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'admin@vrp.com', 'ADMIN', true, NOW()),
(2, 'client1', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'client1@vrp.com', 'CLIENT', true, NOW()),
(3, 'client2', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'client2@vrp.com', 'CLIENT', true, NOW());

-- Insertion des dépôts
INSERT IGNORE INTO depots (id, nom, adresse, latitude, longitude, code_postal, ville, pays, est_actif, date_creation) VALUES
(1, 'Dépôt Paris', '123 Rue de Paris', 48.8566, 2.3522, '75001', 'Paris', 'France', true, NOW()),
(2, 'Dépôt Lyon', '45 Avenue de Lyon', 45.7640, 4.8357, '69001', 'Lyon', 'France', true, NOW()),
(3, 'Dépôt Marseille', '78 Boulevard de Marseille', 43.2965, 5.3698, '13001', 'Marseille', 'France', true, NOW());

-- Insertion des véhicules
INSERT IGNORE INTO vehicules (id, immatriculation, modele, capacite_poids, capacite_volume, depot_id, heure_debut_travail, heure_fin_travail, temps_service_max, cout_kilometre, est_actif, date_creation) VALUES
(1, 'AB-123-CD', 'Renault Master', 3500.0, 15.0, 1, '08:00:00', '18:00:00', 480, 0.50, true, NOW()),
(2, 'EF-456-GH', 'Mercedes Sprinter', 4000.0, 18.0, 1, '08:00:00', '18:00:00', 480, 0.55, true, NOW()),
(3, 'IJ-789-KL', 'Peugeot Boxer', 3000.0, 12.0, 2, '07:00:00', '17:00:00', 480, 0.45, true, NOW()),
(4, 'MN-012-OP', 'Ford Transit', 3800.0, 16.0, 3, '09:00:00', '19:00:00', 480, 0.52, true, NOW()),
(5, 'QR-345-ST', 'Iveco Daily', 4500.0, 20.0, 2, '08:00:00', '18:00:00', 480, 0.60, true, NOW());

-- Insertion des clients
INSERT IGNORE INTO clients (id, nom, adresse, latitude, longitude, code_postal, ville, pays, quantite_demandee, fenetre_debut, fenetre_fin, temps_service, priorite, telephone, email, est_actif, date_creation) VALUES
(1, 'Client A', '15 Rue du Commerce', 48.8606, 2.3376, '75002', 'Paris', 'France', 500.0, '09:00:00', '11:00:00', 30, 1, '01 23 45 67 89', 'clientA@email.com', true, NOW()),
(2, 'Client B', '22 Avenue des Champs', 48.8698, 2.3075, '75008', 'Paris', 'France', 750.0, '10:00:00', '12:00:00', 45, 2, '01 23 45 67 90', 'clientB@email.com', true, NOW()),
(3, 'Client C', '8 Boulevard Haussmann', 48.8738, 2.2950, '75009', 'Paris', 'France', 600.0, '08:00:00', '10:00:00', 30, 1, '01 23 45 67 91', 'clientC@email.com', true, NOW()),
(4, 'Client L', 'Cours de la République', 45.7620, 4.8380, '69002', 'Lyon', 'France', 700.0, '10:00:00', '12:00:00', 40, 2, '04 72 00 00 02', 'clientL@email.com', true, NOW()),
(5, 'Client M', 'Rue de la République', 45.7600, 4.8360, '69002', 'Lyon', 'France', 400.0, '08:00:00', '10:00:00', 25, 1, '04 72 00 00 03', 'clientM@email.com', true, NOW()),
(6, 'Client D', '33 Rue de Rivoli', 48.8562, 2.3522, '75004', 'Paris', 'France', 400.0, '11:00:00', '13:00:00', 25, 1, '01 23 45 67 92', 'clientD@email.com', true, NOW()),
(7, 'Client E', '19 Place de la Concorde', 48.8656, 2.3212, '75008', 'Paris', 'France', 550.0, '14:00:00', '16:00:00', 35, 2, '01 23 45 67 93', 'clientE@email.com', true, NOW()),
(8, 'Client F', '7 Rue de la Paix', 48.8689, 2.3315, '75002', 'Paris', 'France', 300.0, '09:00:00', '11:00:00', 20, 1, '01 23 45 67 94', 'clientF@email.com', true, NOW()),
(9, 'Client G', '41 Avenue Montaigne', 48.8680, 2.3030, '75008', 'Paris', 'France', 800.0, '10:00:00', '12:00:00', 40, 3, '01 23 45 67 95', 'clientG@email.com', true, NOW()),
(10, 'Client H', '16 Rue Saint-Honoré', 48.8650, 2.3280, '75001', 'Paris', 'France', 450.0, '13:00:00', '15:00:00', 30, 1, '01 23 45 67 96', 'clientH@email.com', true, NOW()),
(11, 'Client I', '28 Rue Cambon', 48.8660, 2.3250, '75001', 'Paris', 'France', 350.0, '11:00:00', '13:00:00', 25, 1, '01 23 45 67 97', 'clientI@email.com', true, NOW()),
(12, 'Client J', '12 Place Vendôme', 48.8670, 2.3270, '75001', 'Paris', 'France', 600.0, '14:00:00', '16:00:00', 35, 2, '01 23 45 67 98', 'clientJ@email.com', true, NOW()),
(13, 'Client K', 'Boulevard de la Croix-Rousse', 45.7710, 4.8320, '69004', 'Lyon', 'France', 500.0, '09:00:00', '11:00:00', 30, 1, '04 72 00 00 01', 'clientK@email.com', true, NOW()),

(14, 'Client N', 'Vieux Port', 43.2950, 5.3700, '13002', 'Marseille', 'France', 550.0, '09:00:00', '11:00:00', 30, 1, '04 91 00 00 01', 'clientN@email.com', true, NOW()),
(15, 'Client O', 'La Canebière', 43.2980, 5.3750, '13001', 'Marseille', 'France', 650.0, '10:00:00', '12:00:00', 35, 2, '04 91 00 00 02', 'clientO@email.com', true, NOW());
