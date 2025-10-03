package arona.commerce.vente.bigueshop.repository;

import arona.commerce.vente.bigueshop.model.CartItem;
import arona.commerce.vente.bigueshop.model.Cart;
import arona.commerce.vente.bigueshop.model.Product;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité CartItem
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    List<CartItem> findByCart(Cart cart);
    
    List<CartItem> findByProduct(Product product);
    
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
    
    @Query("SELECT ci FROM CartItem ci WHERE ci.cart = :cart AND ci.product = :product " +
           "AND (:selectedSize IS NULL OR ci.selectedSize = :selectedSize) " +
           "AND (:selectedColor IS NULL OR ci.selectedColor = :selectedColor)")
    Optional<CartItem> findByCartAndProductAndVariants(@Param("cart") Cart cart, 
                                                        @Param("product") Product product,
                                                        @Param("selectedSize") String selectedSize,
                                                        @Param("selectedColor") String selectedColor);
    
    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.user.id = :userId")
    List<CartItem> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT ci FROM CartItem ci WHERE ci.updatedAt < :cutoffDate")
    List<CartItem> findOldCartItems(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    @Query("SELECT ci.product, COUNT(ci) as frequency " +
           "FROM CartItem ci GROUP BY ci.product ORDER BY frequency DESC")
    List<Object[]> findMostAddedToCartProducts();
    
    @Query("SELECT SUM(ci.quantity) FROM CartItem ci WHERE ci.product = :product")
    Long getTotalQuantityInCarts(@Param("product") Product product);
    
    @Query("SELECT COUNT(DISTINCT ci.cart.user) FROM CartItem ci WHERE ci.product = :product")
    Long getUniqueUsersWithProductInCart(@Param("product") Product product);
    
    void deleteByCart(Cart cart);
    
    void deleteByProduct(Product product);
}