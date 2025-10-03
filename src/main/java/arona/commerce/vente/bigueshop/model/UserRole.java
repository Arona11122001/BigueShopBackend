package arona.commerce.vente.bigueshop.model;

/**
 * Énumération des rôles des utilisateurs
 */
public enum UserRole {
    ADMIN("Administrateur"),
    CLIENT("Client");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}