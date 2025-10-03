package arona.commerce.vente.bigueshop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO pour la modification d'une commande
 */
public class UpdateOrderRequest {
    
    @NotEmpty(message = "La liste des articles ne peut pas être vide")
    @Valid
    private List<OrderItemUpdate> orderItems;
    
    @NotNull(message = "Le montant total est requis")
    @Positive(message = "Le montant total doit être positif")
    private BigDecimal totalAmount;
    
    // Constructeurs
    public UpdateOrderRequest() {}
    
    public UpdateOrderRequest(List<OrderItemUpdate> orderItems, BigDecimal totalAmount) {
        this.orderItems = orderItems;
        this.totalAmount = totalAmount;
    }
    
    // Getters et Setters
    public List<OrderItemUpdate> getOrderItems() {
        return orderItems;
    }
    
    public void setOrderItems(List<OrderItemUpdate> orderItems) {
        this.orderItems = orderItems;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    /**
     * DTO pour la mise à jour d'un article de commande
     */
    public static class OrderItemUpdate {
        
        @NotNull(message = "L'ID du produit est requis")
        private Long productId;
        
        @NotNull(message = "La quantité est requise")
        @Positive(message = "La quantité doit être positive")
        private Integer quantity;
        
        @NotNull(message = "Le prix est requis")
        @Positive(message = "Le prix doit être positif")
        private BigDecimal price;
        
        private String selectedSize;
        private String selectedColor;
        
        // Constructeurs
        public OrderItemUpdate() {}
        
        public OrderItemUpdate(Long productId, Integer quantity, BigDecimal price, String selectedSize, String selectedColor) {
            this.productId = productId;
            this.quantity = quantity;
            this.price = price;
            this.selectedSize = selectedSize;
            this.selectedColor = selectedColor;
        }
        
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