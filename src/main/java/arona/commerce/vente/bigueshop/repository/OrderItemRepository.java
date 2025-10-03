package arona.commerce.vente.bigueshop.repository;

import arona.commerce.vente.bigueshop.model.OrderItem;
import arona.commerce.vente.bigueshop.model.Order;
import arona.commerce.vente.bigueshop.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour l'entité OrderItem
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    List<OrderItem> findByOrder(Order order);
    
    List<OrderItem> findByProduct(Product product);
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.user.id = :userId")
    List<OrderItem> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.createdAt BETWEEN :startDate AND :endDate")
    List<OrderItem> findByOrderDateBetween(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT oi.product, SUM(oi.quantity) as totalSold " +
           "FROM OrderItem oi WHERE oi.order.status = 'LIVRE' " +
           "GROUP BY oi.product ORDER BY totalSold DESC")
    List<Object[]> findBestSellingProducts();
    
    @Query("SELECT oi.product, SUM(oi.quantity) as totalSold " +
           "FROM OrderItem oi WHERE oi.order.status = 'LIVRE' " +
           "AND oi.order.deliveredAt BETWEEN :startDate AND :endDate " +
           "GROUP BY oi.product ORDER BY totalSold DESC")
    List<Object[]> findBestSellingProductsByPeriod(@Param("startDate") LocalDateTime startDate, 
                                                    @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(oi.quantity) FROM OrderItem oi WHERE oi.product = :product AND oi.order.status = 'LIVRE'")
    Long getTotalSoldQuantity(@Param("product") Product product);
    
    @Query("SELECT SUM(oi.price * oi.quantity) FROM OrderItem oi WHERE oi.product = :product AND oi.order.status = 'LIVRE'")
    BigDecimal getTotalRevenueByProduct(@Param("product") Product product);
    
    @Query("SELECT COUNT(DISTINCT oi.order.user) FROM OrderItem oi WHERE oi.product = :product AND oi.order.status = 'LIVRE'")
    Long getUniqueCustomersByProduct(@Param("product") Product product);
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.product = :product ORDER BY oi.order.createdAt DESC")
    List<OrderItem> findRecentOrdersByProduct(@Param("product") Product product);
}