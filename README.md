# Bigue Shop - Plateforme E-commerce

Une plateforme e-commerce moderne et intuitive développée avec Spring Boot, conçue spécialement pour la vente d'habits cousus à la main.

## 🌟 Fonctionnalités Principales

### Pour les Clients
- ✅ **Inscription et Authentification** - Création de compte et connexion sécurisée
- ✅ **Catalogue de Produits** - Navigation par catégories avec recherche et filtres
- ✅ **Panier d'Achat** - Ajout, modification et suppression d'articles
- ✅ **Gestion des Commandes** - Création, suivi et historique des commandes
- ✅ **Profil Utilisateur** - Gestion des informations personnelles et mot de passe

### Pour les Administrateurs
- ✅ **Gestion des Produits** - CRUD complet avec gestion des stocks
- ✅ **Gestion des Catégories** - Organisation du catalogue
- ✅ **Gestion des Commandes** - Suivi du processus de vente
- ✅ **Gestion des Utilisateurs** - Administration des comptes clients
- ✅ **Tableau de Bord** - Statistiques et analytics de vente
- ✅ **Interface d'Administration** - Outils de gestion complets

## 🛠️ Technologies Utilisées

- **Backend Framework**: Spring Boot 3.5.6
- **Langage**: Java 17
- **Base de Données**: H2 (développement) / MySQL (production)
- **ORM**: Spring Data JPA
- **Sécurité**: Spring Security + JWT
- **Documentation API**: Swagger/OpenAPI 3
- **Build Tool**: Maven
- **Validation**: Bean Validation (JSR-303)

## 📋 Prérequis

- Java 17 ou supérieur
- Maven 3.6+
- IDE recommandé: IntelliJ IDEA ou Eclipse
- Base de données MySQL (pour la production)

## 🚀 Installation et Démarrage

### 1. Cloner le Projet
```bash
git clone <repository-url>
cd bigueshop
```

### 2. Configuration de la Base de Données

#### Développement (H2 - Configuration par défaut)
La base de données H2 est préconfigurée et se lance automatiquement.

#### Production (MySQL)
1. Créer une base de données MySQL :
```sql
CREATE DATABASE bigueshop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Modifier `application.properties` :
```properties
# Commenter la configuration H2 et décommenter MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/bigueshop
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

### 3. Compilation et Démarrage
```bash
# Compiler le projet
mvn clean compile

# Démarrer l'application
mvn spring-boot:run
```

L'application sera accessible sur : `http://localhost:8080`

## 📚 Documentation API

### Swagger UI
Une fois l'application démarrée, accédez à la documentation interactive :
- **URL**: `http://localhost:8080/swagger-ui.html`
- **API Docs**: `http://localhost:8080/v3/api-docs`

### Console H2 (Développement)
Pour accéder à la base de données H2 :
- **URL**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:bigueshop`
- **Username**: `sa`
- **Password**: (vide)

## 🔐 Authentification et Sécurité

### JWT Token
L'application utilise JWT pour l'authentification :
- **Header**: `Authorization: Bearer <token>`
- **Expiration**: 24 heures
- **Refresh**: Reconnexion nécessaire après expiration

### Rôles Utilisateurs
- **CLIENT**: Accès aux fonctionnalités d'achat
- **ADMIN**: Accès complet à l'administration

### Comptes par Défaut
Aucun compte n'est créé par défaut. Utilisez l'endpoint de registration pour créer des comptes.

## 🌐 Endpoints API Principaux

### Authentification
- `POST /api/auth/register` - Inscription
- `POST /api/auth/login` - Connexion
- `GET /api/auth/profile` - Profil utilisateur
- `PUT /api/auth/profile` - Modifier le profil

### Produits
- `GET /api/products` - Liste des produits
- `GET /api/products/{id}` - Détails d'un produit
- `GET /api/products/search` - Recherche de produits
- `GET /api/products/category/{categoryId}` - Produits par catégorie

### Catégories
- `GET /api/categories` - Liste des catégories
- `GET /api/categories/{id}` - Détails d'une catégorie

### Panier (Authentification requise)
- `GET /api/cart` - Contenu du panier
- `POST /api/cart/add` - Ajouter au panier
- `PUT /api/cart/update/{itemId}` - Modifier quantité
- `DELETE /api/cart/remove/{itemId}` - Supprimer du panier

### Commandes (Authentification requise)
- `POST /api/orders` - Créer une commande
- `GET /api/orders/my-orders` - Mes commandes
- `GET /api/orders/{id}` - Détails d'une commande

### Administration (Rôle ADMIN requis)
- `GET /api/admin/users` - Gestion des utilisateurs
- `POST /api/products` - Créer un produit
- `PUT /api/products/{id}` - Modifier un produit
- `GET /api/orders/all` - Toutes les commandes
- `GET /api/admin/stats/dashboard` - Statistiques

## 📁 Structure du Projet

```
src/main/java/arona/commerce/vente/bigueshop/
├── config/              # Configuration (Security, CORS, Swagger)
├── controller/          # Contrôleurs REST
├── dto/                 # Data Transfer Objects
├── exception/           # Gestion des exceptions
├── model/               # Entités JPA
├── repository/          # Repositories Spring Data
├── service/             # Logique métier
├── util/                # Classes utilitaires
└── BigueshopApplication.java
```

## 🔧 Configuration

### Variables d'Environnement
Vous pouvez surcharger la configuration via des variables d'environnement :

```bash
# Base de données
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/bigueshop
export SPRING_DATASOURCE_USERNAME=your_username
export SPRING_DATASOURCE_PASSWORD=your_password

# JWT
export JWT_SECRET=your-secret-key
export JWT_EXPIRATION=86400000

# Profil Spring
export SPRING_PROFILES_ACTIVE=prod
```

### Profils Spring
- **dev** (défaut): Configuration développement avec H2
- **prod**: Configuration production avec MySQL

## 📊 Fonctionnalités Métier

### Gestion des Stocks
- Suivi automatique des quantités
- Alertes de stock faible
- Prévention des ventes sans stock

### Processus de Commande
1. **En Attente** - Commande créée
2. **Confirmée** - Validée par l'admin
3. **En Préparation** - En cours de préparation
4. **Prête à Livrer** - Prête pour expédition
5. **Livrée** - Commande terminée
6. **Annulée** - Commande annulée

### Système de Paiement
- Suivi du statut de paiement
- Gestion des paiements en attente/confirmés

## 🧪 Tests

```bash
# Exécuter tous les tests
mvn test

# Tests avec couverture
mvn test jacoco:report
```

## 🚀 Déploiement

### Docker (Optionnel)
```bash
# Créer l'image Docker
docker build -t bigueshop .

# Lancer avec Docker Compose
docker-compose up -d
```

### Jar Exécutable
```bash
# Créer le JAR
mvn clean package

# Exécuter
java -jar target/bigueshop-1.0.0.jar
```

## 📝 TODO / Améliorations Futures

- [ ] **Gestion des Images** - Upload et stockage des images produits
- [ ] **Système de Notifications** - Email et SMS
- [ ] **Multi-langues** - Support français/anglais
- [ ] **Cache Redis** - Améliorer les performances
- [ ] **Tests Automatisés** - Couverture complète
- [ ] **CI/CD Pipeline** - Déploiement automatique
- [ ] **Système de Reviews** - Avis clients
- [ ] **Programme de Fidélité** - Points et récompenses
- [ ] **Analytics Avancés** - Tableaux de bord détaillés
- [ ] **API Mobile** - Endpoints optimisés mobile

## 🐛 Résolution de Problèmes

### Erreurs Courantes

1. **Port 8080 déjà utilisé**
```bash
# Changer le port dans application.properties
server.port=8081
```

2. **Erreur de connexion base de données**
- Vérifier que MySQL est démarré
- Valider les credentials dans application.properties

3. **Erreur JWT Token**
- Vérifier que le token est inclus dans l'header
- S'assurer que le token n'est pas expiré

## 📞 Support

Pour toute question ou problème :
- **Email**: contact@bigueshop.com
- **Documentation**: Swagger UI à `/swagger-ui.html`
- **Issues**: Créer une issue sur le repository

## 📄 Licence

Ce projet est sous licence MIT. Voir le fichier `LICENSE` pour plus de détails.

---

**Bigue Shop** - Développé avec ❤️ pour soutenir l'artisanat local sénégalais.#   B u i l d   u p d a t e d  
 