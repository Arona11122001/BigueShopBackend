package arona.commerce.vente.bigueshop.dto;

import arona.commerce.vente.bigueshop.model.PaymentMethod;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * DTO pour passer une commande
 */
public class CreateOrderRequest {
    
    @NotNull(message = "La méthode de paiement est obligatoire")
    private PaymentMethod paymentMethod;
    
    @NotBlank(message = "Le prénom de livraison est obligatoire")
    private String deliveryFirstName;
    
    @NotBlank(message = "Le nom de livraison est obligatoire")
    private String deliveryLastName;
    
    @NotBlank(message = "L'adresse de livraison est obligatoire")
    private String deliveryAddress;
    
    @NotBlank(message = "La ville de livraison est obligatoire")
    private String deliveryCity;
    
    private String deliveryPostalCode;
    
    @NotBlank(message = "Le pays de livraison est obligatoire")
    private String deliveryCountry;
    
    private String deliveryPhoneNumber;
    
    @Email(message = "Format d'email invalide")
    private String deliveryEmail;
    
    private String customerNotes;
    
    // Pour les utilisateurs anonymes, liste des items directement
    private List<OrderItemRequest> items;

    // Constructeurs
    public CreateOrderRequest() {}

    // Getters et Setters
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getDeliveryFirstName() {
        return deliveryFirstName;
    }

    public void setDeliveryFirstName(String deliveryFirstName) {
        this.deliveryFirstName = deliveryFirstName;
    }

    public String getDeliveryLastName() {
        return deliveryLastName;
    }

    public void setDeliveryLastName(String deliveryLastName) {
        this.deliveryLastName = deliveryLastName;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getDeliveryCity() {
        return deliveryCity;
    }

    public void setDeliveryCity(String deliveryCity) {
        this.deliveryCity = deliveryCity;
    }

    public String getDeliveryPostalCode() {
        return deliveryPostalCode;
    }

    public void setDeliveryPostalCode(String deliveryPostalCode) {
        this.deliveryPostalCode = deliveryPostalCode;
    }

    public String getDeliveryCountry() {
        return deliveryCountry;
    }

    public void setDeliveryCountry(String deliveryCountry) {
        this.deliveryCountry = deliveryCountry;
    }

    public String getDeliveryPhoneNumber() {
        return deliveryPhoneNumber;
    }

    public void setDeliveryPhoneNumber(String deliveryPhoneNumber) {
        this.deliveryPhoneNumber = deliveryPhoneNumber;
    }

    public String getDeliveryEmail() {
        return deliveryEmail;
    }

    public void setDeliveryEmail(String deliveryEmail) {
        this.deliveryEmail = deliveryEmail;
    }

    public String getCustomerNotes() {
        return customerNotes;
    }

    public void setCustomerNotes(String customerNotes) {
        this.customerNotes = customerNotes;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }

    /**
     * Classe interne pour représenter un item de commande
     */
    public static class OrderItemRequest {
        @NotNull(message = "L'ID du produit est obligatoire")
        private Long productId;
        
        @NotNull(message = "La quantité est obligatoire")
        private Integer quantity;
        
        @NotNull(message = "Le prix est obligatoire")
        private BigDecimal price;
        
        private String selectedSize;
        private String selectedColor;

        // Constructeurs
        public OrderItemRequest() {}

        // Getters et Setters
        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public void setPrice(BigDecimal price) {
            this.price = price;
        }

        public String getSelectedSize() {
            return selectedSize;
        }

        public void setSelectedSize(String selectedSize) {
            this.selectedSize = selectedSize;
        }

        public String getSelectedColor() {
            return selectedColor;
        }

        public void setSelectedColor(String selectedColor) {
            this.selectedColor = selectedColor;
        }
    }
}