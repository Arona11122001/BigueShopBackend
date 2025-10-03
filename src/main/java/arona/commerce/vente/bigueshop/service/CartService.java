package arona.commerce.vente.bigueshop.service;

import arona.commerce.vente.bigueshop.dto.AddToCartRequest;
import arona.commerce.vente.bigueshop.exception.BusinessException;
import arona.commerce.vente.bigueshop.exception.ResourceNotFoundException;
import arona.commerce.vente.bigueshop.model.Cart;
import arona.commerce.vente.bigueshop.model.CartItem;
import arona.commerce.vente.bigueshop.model.Product;
import arona.commerce.vente.bigueshop.model.User;
import arona.commerce.vente.bigueshop.repository.CartItemRepository;
import arona.commerce.vente.bigueshop.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion du panier
 */
@Service
@Transactional
public class CartService {
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private UserService userService;

    /**
     * Obtenir ou créer le panier d'un utilisateur
     */
    public Cart getOrCreateCart(Long userId) {
        User user = userService.getUserById(userId);
        Optional<Cart> existingCart = cartRepository.findByUser(user);
        
        if (existingCart.isPresent()) {
            return existingCart.get();
        }
        
        return createCartForUser(user);
    }

    /**
     * Créer un panier pour un utilisateur
     */
    public Cart createCartForUser(User user) {
        Cart cart = new Cart(user);
        return cartRepository.save(cart);
    }

    /**
     * Obtenir le panier d'un utilisateur
     */
    public Cart getUserCart(Long userId) {
        User user = userService.getUserById(userId);
        return cartRepository.findByUser(user)
            .orElseThrow(() -> new ResourceNotFoundException("Cart", "userId", userId));
    }

    /**
     * Ajouter un produit au panier
     */
    public CartItem addToCart(Long userId, AddToCartRequest request) {
        Cart cart = getOrCreateCart(userId);
        Product product = productService.getProductById(request.getProductId());
        
        // Vérifier la disponibilité du produit
        if (!product.isAvailable()) {
            throw new BusinessException("Ce produit n'est pas disponible actuellement");
        }
        
        // Vérifier le stock
        if (product.getStock() < request.getQuantity()) {
            throw new BusinessException("Stock insuffisant. Stock disponible: " + product.getStock());
        }
        
        // Vérifier les quantités (simplifiées)
        if (request.getQuantity() < 1) {
            throw new BusinessException("Quantité minimum: 1");
        }
        
        if (request.getQuantity() > 100) {
            throw new BusinessException("Quantité maximum: 100");
        }
        
        // Vérifier si le produit existe déjà dans le panier avec les mêmes variantes
        Optional<CartItem> existingItem = cartItemRepository.findByCartAndProductAndVariants(
            cart, product, request.getSelectedSize(), request.getSelectedColor());
        
        if (existingItem.isPresent()) {
            // Mettre à jour la quantité
            CartItem cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + request.getQuantity();
            
            if (product.getStock() < newQuantity) {
                throw new BusinessException("Stock insuffisant. Stock disponible: " + product.getStock());
            }
            
            cartItem.setQuantity(newQuantity);
            cartItem.setCustomerNotes(request.getCustomerNotes());
            return cartItemRepository.save(cartItem);
        } else {
            // Créer un nouvel article
            CartItem cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());
            cartItem.setSelectedSize(request.getSelectedSize());
            cartItem.setSelectedColor(request.getSelectedColor());
            cartItem.setCustomerNotes(request.getCustomerNotes());
            
            return cartItemRepository.save(cartItem);
        }
    }

    /**
     * Mettre à jour la quantité d'un article dans le panier
     */
    public CartItem updateCartItemQuantity(Long userId, Long cartItemId, Integer newQuantity) {
        Cart cart = getUserCart(userId);
        CartItem cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));
        
        // Vérifier que l'article appartient au panier de l'utilisateur
        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new BusinessException("Cet article ne vous appartient pas");
        }
        
        if (newQuantity <= 0) {
            cartItemRepository.delete(cartItem);
            return null;
        }
        
        // Vérifier le stock
        if (cartItem.getProduct().getStock() < newQuantity) {
            throw new BusinessException("Stock insuffisant. Stock disponible: " + 
                cartItem.getProduct().getStock());
        }
        
        cartItem.setQuantity(newQuantity);
        return cartItemRepository.save(cartItem);
    }

    /**
     * Supprimer un article du panier
     */
    public void removeFromCart(Long userId, Long cartItemId) {
        Cart cart = getUserCart(userId);
        CartItem cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));
        
        // Vérifier que l'article appartient au panier de l'utilisateur
        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new BusinessException("Cet article ne vous appartient pas");
        }
        
        cartItemRepository.delete(cartItem);
    }

    /**
     * Vider le panier
     */
    public void clearCart(Long userId) {
        // Pour les utilisateurs anonymes, ne rien faire
        // car il n'y a pas de panier persistant
        if (userId == null) {
            return;
        }
        
        Cart cart = getUserCart(userId);
        cartItemRepository.deleteByCart(cart);
    }

    /**
     * Obtenir les articles du panier
     */
    public List<CartItem> getCartItems(Long userId) {
        // Pour les utilisateurs anonymes, retourner une liste vide
        // car les données viennent directement du frontend
        if (userId == null) {
            return new ArrayList<>();
        }
        
        Cart cart = getUserCart(userId);
        return cartItemRepository.findByCart(cart);
    }

    /**
     * Valider le panier avant commande
     */
    public void validateCart(Long userId) {
        // Pour les utilisateurs anonymes, on ne valide pas le panier
        // car les données viennent directement du frontend
        if (userId == null) {
            return; // Pas de validation pour les utilisateurs anonymes
        }
        
        Cart cart = getUserCart(userId);
        List<CartItem> items = cartItemRepository.findByCart(cart);
        
        if (items.isEmpty()) {
            throw new BusinessException("Le panier est vide");
        }
        
        for (CartItem item : items) {
            Product product = item.getProduct();
            
            // Vérifier la disponibilité
            if (!product.isAvailable()) {
                throw new BusinessException("Le produit '" + product.getName() + "' n'est plus disponible");
            }
            
            // Vérifier le stock
            if (product.getStock() < item.getQuantity()) {
                throw new BusinessException("Stock insuffisant pour '" + product.getName() + 
                    "'. Stock disponible: " + product.getStock());
            }
        }
    }

    /**
     * Obtenir les paniers abandonnés
     */
    public List<Cart> getAbandonedCarts(int daysOld) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        return cartRepository.findAbandonedCarts(cutoffDate);
    }

    /**
     * Obtenir les paniers non vides
     */
    public List<Cart> getNonEmptyCarts() {
        return cartRepository.findNonEmptyCarts();
    }

    /**
     * Compter les paniers non vides
     */
    public long countNonEmptyCarts() {
        return cartRepository.countNonEmptyCarts();
    }

    /**
     * Obtenir la taille moyenne des paniers
     */
    public Double getAverageCartSize() {
        return cartRepository.getAverageCartSize();
    }

    /**
     * Supprimer les articles non disponibles du panier
     */
    public void removeUnavailableItems(Long userId) {
        Cart cart = getUserCart(userId);
        List<CartItem> items = cartItemRepository.findByCart(cart);
        
        items.stream()
            .filter(item -> !item.getProduct().isAvailable())
            .forEach(cartItemRepository::delete);
    }

    /**
     * Synchroniser les quantités avec le stock disponible
     */
    public void synchronizeWithStock(Long userId) {
        Cart cart = getUserCart(userId);
        List<CartItem> items = cartItemRepository.findByCart(cart);
        
        for (CartItem item : items) {
            Product product = item.getProduct();
            if (item.getQuantity() > product.getStock()) {
                if (product.getStock() > 0) {
                    item.setQuantity(product.getStock());
                    cartItemRepository.save(item);
                } else {
                    cartItemRepository.delete(item);
                }
            }
        }
    }
}