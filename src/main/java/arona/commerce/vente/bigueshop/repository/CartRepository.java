package arona.commerce.vente.bigueshop.repository;

import arona.commerce.vente.bigueshop.model.Cart;
import arona.commerce.vente.bigueshop.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Cart
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    
    Optional<Cart> findByUser(User user);
    
    Optional<Cart> findByUserId(Long userId);
    
    boolean existsByUser(User user);
    
    @Query("SELECT c FROM Cart c WHERE c.updatedAt < :cutoffDate")
    List<Cart> findAbandonedCarts(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    @Query("SELECT c FROM Cart c WHERE SIZE(c.cartItems) > 0")
    List<Cart> findNonEmptyCarts();
    
    @Query("SELECT c FROM Cart c WHERE SIZE(c.cartItems) = 0")
    List<Cart> findEmptyCarts();
    
    @Query("SELECT COUNT(c) FROM Cart c WHERE SIZE(c.cartItems) > 0")
    long countNonEmptyCarts();
    
    @Query("SELECT AVG(SIZE(c.cartItems)) FROM Cart c WHERE SIZE(c.cartItems) > 0")
    Double getAverageCartSize();
}