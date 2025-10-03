-- Script de création de la base de données pour Bigue Shop
-- Exécutez ce script dans MySQL pour créer la base de données

-- Créer la base de données si elle n'existe pas
CREATE DATABASE IF NOT EXISTS dbtailleur 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- Utiliser la base de données
USE dbtailleur;

-- Créer un utilisateur spécifique pour l'application (optionnel)
-- CREATE USER IF NOT EXISTS 'bigueshop'@'localhost' IDENTIFIED BY 'bigueshop123';
-- GRANT ALL PRIVILEGES ON dbtailleur.* TO 'bigueshop'@'localhost';
-- FLUSH PRIVILEGES;

-- Les tables seront créées automatiquement par Spring Boot / Hibernate
-- grâce à la configuration spring.jpa.hibernate.ddl-auto=update

SELECT 'Base de données dbtailleur créée avec succès!' as Message;