package arona.commerce.vente.bigueshop.util;

import arona.commerce.vente.bigueshop.dto.*;
import arona.commerce.vente.bigueshop.model.*;

import java.math.BigDecimal;
import java.util.stream.Collectors;

/**
 * Utilitaires pour convertir les entités en DTOs
 */
public class DTOMapper {
    
    /**
     * Convertit une Category en CategoryDTO
     */
    public static CategoryDTO toCategoryDTO(Category category) {
        if (category == null) return null;
        
        return new CategoryDTO(
            category.getId(),
            category.getName(),
            category.getDescription(),
            null, // imageUrl n'existe pas dans Category
            category.isActive(),
            category.getCreatedAt(),
            category.getUpdatedAt()
        );
    }
    
    /**
     * Convertit un Product en ProductDTO
     */
    public static ProductDTO toProductDTO(Product product) {
        if (product == null) return null;
        
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setImageUrl(product.getImageUrl());
        dto.setSize(product.getSize());
        dto.setColor(product.getColor());
        dto.setMaterial(product.getMaterial());
        dto.setFeatured(product.getFeatured());
        dto.setActive(product.getActive());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        
        // Convertir la catégorie (sans les produits pour éviter la référence circulaire)
        if (product.getCategory() != null) {
            dto.setCategory(toCategoryDTO(product.getCategory()));
        }
        
        return dto;
    }
    
    /**
     * Convertit un Cart en CartDTO
     */
    public static CartDTO toCartDTO(Cart cart) {
        if (cart == null) return null;
        
        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        dto.setUserId(cart.getUser() != null ? cart.getUser().getId() : null);
        dto.setSessionId(null); // Cart n'a pas de sessionId dans cette implémentation
        dto.setTotalAmount(cart.getTotalAmount());
        dto.setTotalItems(cart.getTotalItems());
        dto.setStatus("ACTIVE"); // Cart n'a pas de champ status, on met ACTIVE par défaut
        dto.setCreatedAt(cart.getCreatedAt());
        dto.setUpdatedAt(cart.getUpdatedAt());
        
        // Convertir les items du panier
        if (cart.getCartItems() != null) {
            dto.setCartItems(cart.getCartItems().stream()
                .map(DTOMapper::toCartItemDTO)
                .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    /**
     * Convertit un CartItem en CartItemDTO
     */
    public static CartItemDTO toCartItemDTO(CartItem cartItem) {
        if (cartItem == null) return null;
        
        CartItemDTO dto = new CartItemDTO();
        dto.setId(cartItem.getId());
        dto.setCartId(cartItem.getCart() != null ? cartItem.getCart().getId() : null);
        dto.setProductId(cartItem.getProduct() != null ? cartItem.getProduct().getId() : null);
        dto.setProductName(cartItem.getProduct() != null ? cartItem.getProduct().getName() : null);
        dto.setProductImageUrl(cartItem.getProduct() != null ? cartItem.getProduct().getImageUrl() : null);
        dto.setQuantity(cartItem.getQuantity());
        dto.setPrice(cartItem.getUnitPrice());
        dto.setTotalPrice(cartItem.getTotalPrice());
        dto.setSelectedSize(cartItem.getSelectedSize());
        dto.setSelectedColor(cartItem.getSelectedColor());
        dto.setCreatedAt(cartItem.getCreatedAt());
        dto.setUpdatedAt(cartItem.getUpdatedAt());
        
        return dto;
    }
    
    /**
     * Convertit un Order en OrderDTO
     */
    public static OrderDTO toOrderDTO(Order order) {
        if (order == null) return null;
        
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setUserId(order.getUser() != null ? order.getUser().getId() : null);
        // Construire le nom du client à partir des champs de livraison
        if (order.getDeliveryFirstName() != null && order.getDeliveryLastName() != null) {
            dto.setCustomerName(order.getDeliveryFirstName() + " " + order.getDeliveryLastName());
        }
        dto.setCustomerEmail(order.getDeliveryEmail());
        dto.setCustomerPhone(order.getDeliveryPhoneNumber());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setShippingCost(order.getShippingCost());
        dto.setTaxAmount(order.getTaxAmount());
        dto.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
        dto.setPaymentStatus(order.isPaid() ? "PAID" : "PENDING");
        dto.setPaymentMethod(order.getPaymentMethod() != null ? order.getPaymentMethod().name() : null);
        // Construire l'adresse de livraison complète
        dto.setShippingAddress(buildFullAddress(order));
        dto.setBillingAddress(buildFullAddress(order)); // Même adresse pour l'instant
        dto.setShippingMethod("STANDARD"); // Valeur par défaut
        dto.setEstimatedDeliveryDate(order.getShippedAt()); // Utiliser la date d'expédition comme estimation
        dto.setNotes(order.getCustomerNotes());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        
        // Convertir les items de la commande
        if (order.getOrderItems() != null) {
            dto.setOrderItems(order.getOrderItems().stream()
                .map(DTOMapper::toOrderItemDTO)
                .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    /**
     * Convertit un OrderItem en OrderItemDTO
     */
    public static OrderItemDTO toOrderItemDTO(OrderItem orderItem) {
        if (orderItem == null) return null;
        
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(orderItem.getId());
        dto.setOrderId(orderItem.getOrder() != null ? orderItem.getOrder().getId() : null);
        dto.setProductId(orderItem.getProduct() != null ? orderItem.getProduct().getId() : null);
        dto.setProductName(orderItem.getProduct() != null ? orderItem.getProduct().getName() : null);
        dto.setProductImageUrl(orderItem.getProduct() != null ? orderItem.getProduct().getImageUrl() : null);
        dto.setQuantity(orderItem.getQuantity());
        dto.setUnitPrice(orderItem.getPrice());
        dto.setTotalPrice(orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())));
        dto.setSelectedSize(orderItem.getSelectedSize());
        dto.setSelectedColor(orderItem.getSelectedColor());
        dto.setCreatedAt(orderItem.getCreatedAt());
        dto.setUpdatedAt(orderItem.getCreatedAt()); // OrderItem n'a pas de updatedAt
        
        return dto;
    }
    
    /**
     * Construit une adresse complète à partir des champs d'une commande
     */
    private static String buildFullAddress(Order order) {
        StringBuilder address = new StringBuilder();
        
        if (order.getDeliveryAddress() != null) {
            address.append(order.getDeliveryAddress());
        }
        
        if (order.getDeliveryCity() != null) {
            if (address.length() > 0) address.append(", ");
            address.append(order.getDeliveryCity());
        }
        
        if (order.getDeliveryPostalCode() != null) {
            if (address.length() > 0) address.append(" ");
            address.append(order.getDeliveryPostalCode());
        }
        
        if (order.getDeliveryCountry() != null) {
            if (address.length() > 0) address.append(", ");
            address.append(order.getDeliveryCountry());
        }
        
        return address.toString();
    }
}