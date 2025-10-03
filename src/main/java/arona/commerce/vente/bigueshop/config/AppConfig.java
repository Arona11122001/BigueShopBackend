package arona.commerce.vente.bigueshop.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration des propriétés de l'application
 */
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    /**
     * Configuration JWT
     */
    public static class JwtConfig {
        public static final String SECRET_KEY = "bigueshop-secret-key-for-jwt-token-generation-2024";
        public static final long EXPIRATION_TIME = 86400000; // 24 heures en millisecondes
        public static final String TOKEN_PREFIX = "Bearer ";
        public static final String HEADER_STRING = "Authorization";
    }

    /**
     * Configuration de l'application
     */
    public static class App {
        public static final String NAME = "Bigue Shop";
        public static final String VERSION = "1.0.0";
        public static final String DESCRIPTION = "Plateforme e-commerce pour la vente d'habits cousus";
        public static final String CONTACT_EMAIL = "contact@bigueshop.com";
        public static final String ADMIN_EMAIL = "admin@bigueshop.com";
    }

    /**
     * Configuration des fichiers
     */
    public static class FileConfig {
        public static final String UPLOAD_DIR = "uploads/";
        public static final String PRODUCT_IMAGES_DIR = UPLOAD_DIR + "products/";
        public static final String USER_AVATARS_DIR = UPLOAD_DIR + "avatars/";
        public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
        public static final String[] ALLOWED_IMAGE_TYPES = {"jpg", "jpeg", "png", "gif", "webp"};
    }

    /**
     * Configuration des pagination
     */
    public static class PaginationConfig {
        public static final int DEFAULT_PAGE_SIZE = 20;
        public static final int MAX_PAGE_SIZE = 100;
        public static final int PRODUCTS_PER_PAGE = 12;
        public static final int ORDERS_PER_PAGE = 10;
        public static final int USERS_PER_PAGE = 20;
    }

    /**
     * Configuration des validations
     */
    public static class ValidationConfig {
        public static final int MIN_PASSWORD_LENGTH = 6;
        public static final int MAX_PASSWORD_LENGTH = 100;
        public static final int MIN_NAME_LENGTH = 2;
        public static final int MAX_NAME_LENGTH = 50;
        public static final int MAX_DESCRIPTION_LENGTH = 1000;
        public static final int MAX_ADDRESS_LENGTH = 200;
        public static final String PHONE_REGEX = "^(\\+221|221)?[0-9]{9}$";
        public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    }

    /**
     * Configuration des prix
     */
    public static class PriceConfig {
        public static final java.math.BigDecimal MIN_PRICE = java.math.BigDecimal.ZERO;
        public static final java.math.BigDecimal MAX_PRICE = new java.math.BigDecimal("999999.99");
        public static final String CURRENCY = "XOF"; // Franc CFA
        public static final String CURRENCY_SYMBOL = "FCFA";
    }

    /**
     * Configuration des stocks
     */
    public static class StockConfig {
        public static final int LOW_STOCK_THRESHOLD = 5;
        public static final int OUT_OF_STOCK_THRESHOLD = 0;
        public static final int MAX_QUANTITY_PER_ORDER = 10;
        public static final int DEFAULT_STOCK_QUANTITY = 1;
    }

    /**
     * Configuration des commandes
     */
    public static class OrderConfig {
        public static final String ORDER_NUMBER_PREFIX = "BG";
        public static final int ORDER_NUMBER_LENGTH = 8;
        public static final int MAX_ITEMS_PER_ORDER = 20;
        public static final long ORDER_EXPIRY_HOURS = 48; // 48 heures pour confirmer
    }

    /**
     * Configuration des notifications
     */
    public static class NotificationConfig {
        public static final boolean SEND_ORDER_CONFIRMATION = true;
        public static final boolean SEND_ORDER_STATUS_UPDATE = true;
        public static final boolean SEND_LOW_STOCK_ALERT = true;
        public static final boolean SEND_NEW_USER_WELCOME = true;
    }

    /**
     * Configuration des caches
     */
    public static class CacheConfig {
        public static final long PRODUCT_CACHE_TTL = 3600; // 1 heure
        public static final long CATEGORY_CACHE_TTL = 7200; // 2 heures
        public static final long USER_CACHE_TTL = 1800; // 30 minutes
    }

    /**
     * Messages d'erreur constants
     */
    public static class ErrorMessages {
        // Authentification
        public static final String INVALID_CREDENTIALS = "Email ou mot de passe incorrect";
        public static final String ACCOUNT_DISABLED = "Compte désactivé";
        public static final String EMAIL_ALREADY_EXISTS = "Cet email est déjà utilisé";
        public static final String TOKEN_EXPIRED = "Token expiré";
        public static final String INVALID_TOKEN = "Token invalide";
        public static final String ACCESS_DENIED = "Accès non autorisé";
        
        // Utilisateurs
        public static final String USER_NOT_FOUND = "Utilisateur non trouvé";
        public static final String CANNOT_DELETE_ADMIN = "Impossible de supprimer un administrateur";
        
        // Produits
        public static final String PRODUCT_NOT_FOUND = "Produit non trouvé";
        public static final String INSUFFICIENT_STOCK = "Stock insuffisant";
        public static final String PRODUCT_OUT_OF_STOCK = "Produit en rupture de stock";
        
        // Catégories
        public static final String CATEGORY_NOT_FOUND = "Catégorie non trouvée";
        public static final String CATEGORY_HAS_PRODUCTS = "Impossible de supprimer une catégorie contenant des produits";
        
        // Commandes
        public static final String ORDER_NOT_FOUND = "Commande non trouvée";
        public static final String EMPTY_CART = "Panier vide";
        public static final String INVALID_ORDER_STATUS = "Statut de commande invalide";
        public static final String ORDER_CANNOT_BE_MODIFIED = "Cette commande ne peut plus être modifiée";
        
        // Panier
        public static final String CART_ITEM_NOT_FOUND = "Article non trouvé dans le panier";
        public static final String INVALID_QUANTITY = "Quantité invalide";
        
        // Fichiers
        public static final String FILE_TOO_LARGE = "Fichier trop volumineux";
        public static final String INVALID_FILE_TYPE = "Type de fichier non autorisé";
        public static final String FILE_UPLOAD_ERROR = "Erreur lors du téléchargement";
        
        // Général
        public static final String VALIDATION_ERROR = "Erreur de validation";
        public static final String INTERNAL_ERROR = "Erreur interne du serveur";
        public static final String RESOURCE_NOT_FOUND = "Ressource non trouvée";
    }

    /**
     * Messages de succès constants
     */
    public static class SuccessMessages {
        public static final String USER_REGISTERED = "Utilisateur enregistré avec succès";
        public static final String LOGIN_SUCCESS = "Connexion réussie";
        public static final String LOGOUT_SUCCESS = "Déconnexion réussie";
        public static final String PROFILE_UPDATED = "Profil mis à jour avec succès";
        public static final String PASSWORD_CHANGED = "Mot de passe modifié avec succès";
        
        public static final String PRODUCT_CREATED = "Produit créé avec succès";
        public static final String PRODUCT_UPDATED = "Produit mis à jour avec succès";
        public static final String PRODUCT_DELETED = "Produit supprimé avec succès";
        
        public static final String CATEGORY_CREATED = "Catégorie créée avec succès";
        public static final String CATEGORY_UPDATED = "Catégorie mise à jour avec succès";
        public static final String CATEGORY_DELETED = "Catégorie supprimée avec succès";
        
        public static final String ORDER_CREATED = "Commande créée avec succès";
        public static final String ORDER_UPDATED = "Commande mise à jour avec succès";
        public static final String ORDER_CANCELLED = "Commande annulée avec succès";
        
        public static final String CART_UPDATED = "Panier mis à jour avec succès";
        public static final String CART_CLEARED = "Panier vidé avec succès";
        
        public static final String FILE_UPLOADED = "Fichier téléchargé avec succès";
    }
}