package arona.commerce.vente.bigueshop.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant le panier d'un utilisateur
 */
@Entity
@Table(name = "carts")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Relations
    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<CartItem> cartItems = new ArrayList<>();

    // Constructeurs
    public Cart() {
    }

    public Cart(User user) {
        this.user = user;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

    // Méthodes utilitaires
    public void addCartItem(CartItem cartItem) {
        // Vérifier si le produit existe déjà dans le panier avec les mêmes variantes
        CartItem existingItem = findCartItem(cartItem.getProduct(), cartItem.getSelectedSize(), cartItem.getSelectedColor());
        
        if (existingItem != null) {
            // Augmenter la quantité de l'article existant
            existingItem.setQuantity(existingItem.getQuantity() + cartItem.getQuantity());
        } else {
            // Ajouter le nouvel article
            cartItems.add(cartItem);
            cartItem.setCart(this);
        }
    }

    public void removeCartItem(CartItem cartItem) {
        cartItems.remove(cartItem);
        cartItem.setCart(null);
    }

    public void updateCartItemQuantity(Long cartItemId, Integer newQuantity) {
        CartItem cartItem = cartItems.stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .orElse(null);
        
        if (cartItem != null) {
            if (newQuantity <= 0) {
                removeCartItem(cartItem);
            } else {
                cartItem.setQuantity(newQuantity);
            }
        }
    }

    public void clearCart() {
        cartItems.clear();
    }

    public BigDecimal getTotalAmount() {
        return cartItems.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getTotalItems() {
        return cartItems.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public int getUniqueItemsCount() {
        return cartItems.size();
    }

    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    public boolean containsProduct(Product product) {
        return cartItems.stream()
                .anyMatch(item -> item.getProduct().equals(product));
    }

    public CartItem findCartItem(Product product, String size, String color) {
        return cartItems.stream()
                .filter(item -> item.getProduct().equals(product) &&
                        ((item.getSelectedSize() == null && size == null) || 
                         (item.getSelectedSize() != null && item.getSelectedSize().equals(size))) &&
                        ((item.getSelectedColor() == null && color == null) || 
                         (item.getSelectedColor() != null && item.getSelectedColor().equals(color))))
                .findFirst()
                .orElse(null);
    }

    public List<CartItem> getAvailableItems() {
        return cartItems.stream()
                .filter(item -> item.getProduct().isAvailable())
                .toList();
    }

    public List<CartItem> getUnavailableItems() {
        return cartItems.stream()
                .filter(item -> !item.getProduct().isAvailable())
                .toList();
    }

    public boolean hasUnavailableItems() {
        return cartItems.stream()
                .anyMatch(item -> !item.getProduct().isAvailable());
    }

    public void removeUnavailableItems() {
        cartItems.removeIf(item -> !item.getProduct().isAvailable());
    }

    public boolean validateStock() {
        return cartItems.stream()
                .allMatch(item -> item.getProduct().getStock() >= item.getQuantity());
    }

    public List<CartItem> getOutOfStockItems() {
        return cartItems.stream()
                .filter(item -> item.getProduct().getStock() < item.getQuantity())
                .toList();
    }

    @Override
    public String toString() {
        return "Cart{" +
                "id=" + id +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", itemsCount=" + cartItems.size() +
                ", totalAmount=" + getTotalAmount() +
                ", updatedAt=" + updatedAt +
                '}';
    }
}