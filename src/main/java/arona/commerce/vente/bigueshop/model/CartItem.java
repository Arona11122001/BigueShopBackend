package arona.commerce.vente.bigueshop.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entité représentant un article dans le panier
 */
@Entity
@Table(name = "cart_items")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1, message = "La quantité doit être d'au moins 1")
    @Column(nullable = false)
    private Integer quantity;

    @Column
    private String selectedSize;

    @Column
    private String selectedColor;

    @Column(columnDefinition = "TEXT")
    private String customerNotes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Relations
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Constructeurs
    public CartItem() {
    }

    public CartItem(Product product, Integer quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public CartItem(Product product, Integer quantity, String selectedSize, String selectedColor) {
        this(product, quantity);
        this.selectedSize = selectedSize;
        this.selectedColor = selectedColor;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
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

    public String getCustomerNotes() {
        return customerNotes;
    }

    public void setCustomerNotes(String customerNotes) {
        this.customerNotes = customerNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    // Méthodes utilitaires
    public BigDecimal getUnitPrice() {
        return product != null ? product.getPrice() : BigDecimal.ZERO;
    }

    public BigDecimal getTotalPrice() {
        return getUnitPrice().multiply(new BigDecimal(quantity));
    }

    public String getProductName() {
        return product != null ? product.getName() : null;
    }

    public String getProductSku() {
        return product != null ? product.getName() : null;
    }

    public String getVariantDescription() {
        StringBuilder description = new StringBuilder();
        
        if (selectedSize != null) {
            description.append("Taille: ").append(selectedSize);
        }
        
        if (selectedColor != null) {
            if (description.length() > 0) {
                description.append(", ");
            }
            description.append("Couleur: ").append(selectedColor);
        }
        
        return description.toString();
    }

    public boolean hasVariant() {
        return selectedSize != null || selectedColor != null;
    }

    public boolean isAvailable() {
        return product != null && product.isAvailable();
    }

    public boolean isInStock() {
        return product != null && product.getStock() >= quantity;
    }

    public boolean canIncreaseQuantity() {
        return product != null && product.getStock() > quantity;
    }

    public int getMaxAvailableQuantity() {
        return product != null ? product.getStock() : 0;
    }

    public void increaseQuantity() {
        if (canIncreaseQuantity()) {
            this.quantity++;
        }
    }

    public void decreaseQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
        }
    }

    public void setQuantitySafely(Integer newQuantity) {
        if (newQuantity != null && newQuantity > 0) {
            int maxQuantity = getMaxAvailableQuantity();
            this.quantity = Math.min(newQuantity, maxQuantity);
        }
    }

    // Conversion vers OrderItem
    public OrderItem toOrderItem() {
        OrderItem orderItem = new OrderItem();
        orderItem.setProduct(this.product);
        orderItem.setQuantity(this.quantity);
        orderItem.setPrice(this.getUnitPrice());
        orderItem.setSelectedSize(this.selectedSize);
        orderItem.setSelectedColor(this.selectedColor);
        orderItem.setCustomerNotes(this.customerNotes);
        return orderItem;
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "id=" + id +
                ", quantity=" + quantity +
                ", selectedSize=" + selectedSize +
                ", selectedColor=" + selectedColor +
                ", product=" + (product != null ? product.getName() : "null") +
                ", totalPrice=" + getTotalPrice() +
                '}';
    }
}