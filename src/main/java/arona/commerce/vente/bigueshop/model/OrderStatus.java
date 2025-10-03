package arona.commerce.vente.bigueshop.model;

/**
 * Énumération des statuts de commande
 */
public enum OrderStatus {
    EN_ATTENTE("En attente"),
    CONFIRME("Confirmé"),
    EN_PREPARATION("En préparation"),
    PRET_A_LIVRER("Prêt à livrer"),
    LIVRE("Livré"),
    ANNULE("Annulé");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}