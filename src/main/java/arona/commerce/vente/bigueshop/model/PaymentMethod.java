package arona.commerce.vente.bigueshop.model;

/**
 * Énumération des méthodes de paiement
 */
public enum PaymentMethod {
    ESPECES("Espèces"),
    CARTE_BANCAIRE("Carte bancaire"),
    VIREMENT("Virement bancaire"),
    MOBILE_MONEY("Mobile Money"),
    PAYPAL("PayPal"),
    WAVE("Wave"),
    ORANGE_MONEY("Orange Money");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}