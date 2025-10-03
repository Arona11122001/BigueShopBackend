package arona.commerce.vente.bigueshop.controller;

import arona.commerce.vente.bigueshop.dto.AddToCartRequest;
import arona.commerce.vente.bigueshop.dto.ApiResponse;
import arona.commerce.vente.bigueshop.model.Cart;
import arona.commerce.vente.bigueshop.model.CartItem;
import arona.commerce.vente.bigueshop.service.AuthService;
import arona.commerce.vente.bigueshop.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur pour la gestion du panier
 */
@RestController
@RequestMapping("/api/cart")
@Tag(name = "Panier", description = "API pour la gestion du panier d'achat")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private AuthService authService;

    @GetMapping
    @Operation(summary = "Obtenir le panier", description = "Récupère le panier de l'utilisateur connecté")
    public ResponseEntity<ApiResponse> getUserCart() {
        Long userId = authService.getCurrentUserId();
        Cart cart = cartService.getUserCart(userId);
        return ResponseEntity.ok(ApiResponse.success("Panier utilisateur", cart));
    }

    @GetMapping("/items")
    @Operation(summary = "Obtenir les articles du panier", description = "Récupère tous les articles du panier")
    public ResponseEntity<ApiResponse> getCartItems() {
        Long userId = authService.getCurrentUserId();
        List<CartItem> items = cartService.getCartItems(userId);
        return ResponseEntity.ok(ApiResponse.success("Articles du panier", items));
    }

    @PostMapping("/add")
    @Operation(summary = "Ajouter au panier", description = "Ajoute un produit au panier")
    public ResponseEntity<ApiResponse> addToCart(@Valid @RequestBody AddToCartRequest request) {
        Long userId = authService.getCurrentUserId();
        CartItem cartItem = cartService.addToCart(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Produit ajouté au panier", cartItem));
    }

    @PutMapping("/items/{cartItemId}")
    @Operation(summary = "Modifier la quantité", description = "Modifie la quantité d'un article dans le panier")
    public ResponseEntity<ApiResponse> updateCartItemQuantity(
            @PathVariable Long cartItemId,
            @RequestParam Integer quantity) {
        Long userId = authService.getCurrentUserId();
        CartItem cartItem = cartService.updateCartItemQuantity(userId, cartItemId, quantity);
        
        if (cartItem == null) {
            return ResponseEntity.ok(ApiResponse.success("Article supprimé du panier"));
        } else {
            return ResponseEntity.ok(ApiResponse.success("Quantité mise à jour", cartItem));
        }
    }

    @DeleteMapping("/items/{cartItemId}")
    @Operation(summary = "Supprimer du panier", description = "Supprime un article du panier")
    public ResponseEntity<ApiResponse> removeFromCart(@PathVariable Long cartItemId) {
        Long userId = authService.getCurrentUserId();
        cartService.removeFromCart(userId, cartItemId);
        return ResponseEntity.ok(ApiResponse.success("Article supprimé du panier"));
    }

    @DeleteMapping("/clear")
    @Operation(summary = "Vider le panier", description = "Vide complètement le panier")
    public ResponseEntity<ApiResponse> clearCart() {
        Long userId = authService.getCurrentUserId();
        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResponse.success("Panier vidé"));
    }

    @PostMapping("/validate")
    @Operation(summary = "Valider le panier", description = "Valide le panier avant commande")
    public ResponseEntity<ApiResponse> validateCart() {
        Long userId = authService.getCurrentUserId();
        cartService.validateCart(userId);
        return ResponseEntity.ok(ApiResponse.success("Panier validé"));
    }

    @PostMapping("/sync")
    @Operation(summary = "Synchroniser le panier", description = "Synchronise le panier avec le stock disponible")
    public ResponseEntity<ApiResponse> synchronizeCart() {
        Long userId = authService.getCurrentUserId();
        cartService.synchronizeWithStock(userId);
        return ResponseEntity.ok(ApiResponse.success("Panier synchronisé"));
    }

    @PostMapping("/clean")
    @Operation(summary = "Nettoyer le panier", description = "Supprime les articles non disponibles du panier")
    public ResponseEntity<ApiResponse> cleanCart() {
        Long userId = authService.getCurrentUserId();
        cartService.removeUnavailableItems(userId);
        return ResponseEntity.ok(ApiResponse.success("Articles non disponibles supprimés"));
    }

    @GetMapping("/summary")
    @Operation(summary = "Résumé du panier", description = "Récupère un résumé du panier avec totaux")
    public ResponseEntity<ApiResponse> getCartSummary() {
        Long userId = authService.getCurrentUserId();
        Cart cart = cartService.getUserCart(userId);
        
        CartSummary summary = new CartSummary();
        summary.setTotalItems(cart.getTotalItems());
        summary.setUniqueItems(cart.getUniqueItemsCount());
        summary.setTotalAmount(cart.getTotalAmount());
        summary.setIsEmpty(cart.isEmpty());
        summary.setHasUnavailableItems(cart.hasUnavailableItems());
        summary.setValidStock(cart.validateStock());
        
        return ResponseEntity.ok(ApiResponse.success("Résumé du panier", summary));
    }

    /**
     * Classe interne pour le résumé du panier
     */
    public static class CartSummary {
        private int totalItems;
        private int uniqueItems;
        private java.math.BigDecimal totalAmount;
        private boolean isEmpty;
        private boolean hasUnavailableItems;
        private boolean validStock;

        // Getters et Setters
        public int getTotalItems() {
            return totalItems;
        }

        public void setTotalItems(int totalItems) {
            this.totalItems = totalItems;
        }

        public int getUniqueItems() {
            return uniqueItems;
        }

        public void setUniqueItems(int uniqueItems) {
            this.uniqueItems = uniqueItems;
        }

        public java.math.BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(java.math.BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
        }

        public boolean isIsEmpty() {
            return isEmpty;
        }

        public void setIsEmpty(boolean isEmpty) {
            this.isEmpty = isEmpty;
        }

        public boolean isHasUnavailableItems() {
            return hasUnavailableItems;
        }

        public void setHasUnavailableItems(boolean hasUnavailableItems) {
            this.hasUnavailableItems = hasUnavailableItems;
        }

        public boolean isValidStock() {
            return validStock;
        }

        public void setValidStock(boolean validStock) {
            this.validStock = validStock;
        }
    }
}