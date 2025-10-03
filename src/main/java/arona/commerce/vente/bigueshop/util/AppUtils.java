package arona.commerce.vente.bigueshop.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * Utilitaires pour l'application
 */
public class AppUtils {

    private static final Random RANDOM = new SecureRandom();
    private static final String ALPHANUMERIC = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /**
     * Génère un numéro de commande unique
     * Format: BG + YYYYMMDD + 4 caractères aléatoires
     * Exemple: BG20241215XYZW
     */
    public static String generateOrderNumber() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = generateRandomString(4);
        return "BG" + dateStr + randomStr;
    }

    /**
     * Génère une chaîne aléatoire de la longueur spécifiée
     */
    public static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUMERIC.charAt(RANDOM.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }

    /**
     * Génère un nom de fichier unique
     */
    public static String generateUniqueFileName(String originalFileName) {
        String extension = getFileExtension(originalFileName);
        String timestamp = String.valueOf(System.currentTimeMillis());
        String randomStr = generateRandomString(6);
        return timestamp + "_" + randomStr + "." + extension;
    }

    /**
     * Récupère l'extension d'un fichier
     */
    public static String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }

    /**
     * Vérifie si un fichier est une image
     */
    public static boolean isImageFile(String fileName) {
        String extension = getFileExtension(fileName);
        return extension.matches("^(jpg|jpeg|png|gif|webp)$");
    }

    /**
     * Formate un prix en string avec la devise
     */
    public static String formatPrice(java.math.BigDecimal price) {
        if (price == null) {
            return "0 FCFA";
        }
        return String.format("%,.0f FCFA", price);
    }

    /**
     * Valide un numéro de téléphone sénégalais
     */
    public static boolean isValidSenegalPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        // Formats acceptés: +221XXXXXXXXX, 221XXXXXXXXX, XXXXXXXXX
        return phone.matches("^(\\+221|221)?[0-9]{9}$");
    }

    /**
     * Formate un numéro de téléphone sénégalais
     */
    public static String formatSenegalPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return phone;
        }
        
        // Nettoyer le numéro
        String cleanPhone = phone.replaceAll("[^0-9]", "");
        
        // Si le numéro commence par 221, l'enlever
        if (cleanPhone.startsWith("221")) {
            cleanPhone = cleanPhone.substring(3);
        }
        
        // Ajouter le préfixe +221
        if (cleanPhone.length() == 9) {
            return "+221" + cleanPhone;
        }
        
        return phone; // Retourner tel quel si format incorrect
    }

    /**
     * Valide une adresse email
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /**
     * Génère un slug à partir d'un titre
     */
    public static String generateSlug(String title) {
        if (title == null || title.trim().isEmpty()) {
            return "";
        }
        
        return title.trim()
                .toLowerCase()
                .replaceAll("[àáâãäå]", "a")
                .replaceAll("[èéêë]", "e")
                .replaceAll("[ìíîï]", "i")
                .replaceAll("[òóôõö]", "o")
                .replaceAll("[ùúûü]", "u")
                .replaceAll("[ç]", "c")
                .replaceAll("[ñ]", "n")
                .replaceAll("[^a-z0-9\\s-]", "") // Supprimer caractères spéciaux
                .replaceAll("\\s+", "-") // Remplacer espaces par tirets
                .replaceAll("-+", "-") // Supprimer tirets multiples
                .replaceAll("^-|-$", ""); // Supprimer tirets en début/fin
    }

    /**
     * Tronque un texte à la longueur spécifiée
     */
    public static String truncateText(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    /**
     * Calcule le pourcentage de réduction
     */
    public static int calculateDiscountPercentage(java.math.BigDecimal originalPrice, java.math.BigDecimal salePrice) {
        if (originalPrice == null || salePrice == null || 
            originalPrice.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return 0;
        }
        
        java.math.BigDecimal discount = originalPrice.subtract(salePrice);
        java.math.BigDecimal percentage = discount.divide(originalPrice, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new java.math.BigDecimal("100"));
        
        return percentage.intValue();
    }

    /**
     * Vérifie si un mot de passe est sécurisé
     */
    public static boolean isSecurePassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        
        boolean hasUpperCase = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLowerCase = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        
        return hasUpperCase && hasLowerCase && hasDigit;
    }

    /**
     * Génère un message de force du mot de passe
     */
    public static String getPasswordStrengthMessage(String password) {
        if (password == null || password.length() < 6) {
            return "Mot de passe trop court (minimum 6 caractères)";
        }
        
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.chars().anyMatch(Character::isUpperCase)) score++;
        if (password.chars().anyMatch(Character::isLowerCase)) score++;
        if (password.chars().anyMatch(Character::isDigit)) score++;
        if (password.chars().anyMatch(ch -> "!@#$%^&*()_+-=[]{}|;:,.<>?".indexOf(ch) >= 0)) score++;
        
        switch (score) {
            case 0:
            case 1: return "Très faible";
            case 2: return "Faible";
            case 3: return "Moyen";
            case 4: return "Fort";
            case 5: return "Très fort";
            default: return "Indéterminé";
        }
    }

    /**
     * Formate une durée en millisecondes en format lisible
     */
    public static String formatDuration(long milliseconds) {
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) {
            return days + " jour" + (days > 1 ? "s" : "");
        } else if (hours > 0) {
            return hours + " heure" + (hours > 1 ? "s" : "");
        } else if (minutes > 0) {
            return minutes + " minute" + (minutes > 1 ? "s" : "");
        } else {
            return seconds + " seconde" + (seconds > 1 ? "s" : "");
        }
    }

    /**
     * Masque partiellement un email pour l'affichage
     */
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        
        String[] parts = email.split("@");
        String localPart = parts[0];
        String domain = parts[1];
        
        if (localPart.length() <= 2) {
            return email;
        }
        
        String maskedLocal = localPart.charAt(0) + 
                           "*".repeat(localPart.length() - 2) + 
                           localPart.charAt(localPart.length() - 1);
        
        return maskedLocal + "@" + domain;
    }

    /**
     * Masque partiellement un numéro de téléphone pour l'affichage
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) {
            return phone;
        }
        
        String cleanPhone = phone.replaceAll("[^0-9+]", "");
        if (cleanPhone.length() < 6) {
            return phone;
        }
        
        String prefix = cleanPhone.substring(0, 4);
        String suffix = cleanPhone.substring(cleanPhone.length() - 2);
        String middle = "*".repeat(cleanPhone.length() - 6);
        
        return prefix + middle + suffix;
    }
}