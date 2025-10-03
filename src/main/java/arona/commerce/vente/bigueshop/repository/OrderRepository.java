package arona.commerce.vente.bigueshop.repository;

import arona.commerce.vente.bigueshop.model.Order;
import arona.commerce.vente.bigueshop.model.OrderStatus;
import arona.commerce.vente.bigueshop.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Order
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    Optional<Order> findByOrderNumber(String orderNumber);
    
    List<Order> findByUser(User user);
    
    Page<Order> findByUser(User user, Pageable pageable);
    
    List<Order> findByStatus(OrderStatus status);
    
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    
    List<Order> findByUserAndStatus(User user, OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.user = :user ORDER BY o.createdAt DESC")
    List<Order> findByUserOrderByCreatedAtDesc(@Param("user") User user);
    
    @Query("SELECT o FROM Order o WHERE o.status = :status ORDER BY o.createdAt ASC")
    List<Order> findByStatusOrderByCreatedAtAsc(@Param("status") OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<Order> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate AND o.status = :status")
    List<Order> findByCreatedAtBetweenAndStatus(@Param("startDate") LocalDateTime startDate, 
                                                @Param("endDate") LocalDateTime endDate,
                                                @Param("status") OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.totalAmount BETWEEN :minAmount AND :maxAmount")
    List<Order> findByTotalAmountBetween(@Param("minAmount") BigDecimal minAmount, 
                                         @Param("maxAmount") BigDecimal maxAmount);
    
    @Query("SELECT o FROM Order o WHERE " +
           "(LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(o.deliveryFirstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(o.deliveryLastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(o.deliveryEmail) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Order> searchOrders(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    long countByStatus(@Param("status") OrderStatus status);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.user = :user")
    long countByUser(@Param("user") User user);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'LIVRE'")
    BigDecimal getTotalRevenue();
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'LIVRE' AND o.deliveredAt BETWEEN :startDate AND :endDate")
    BigDecimal getRevenueByPeriod(@Param("startDate") LocalDateTime startDate, 
                                  @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    long countOrdersByPeriod(@Param("startDate") LocalDateTime startDate, 
                             @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT AVG(o.totalAmount) FROM Order o WHERE o.status = 'LIVRE'")
    BigDecimal getAverageOrderValue();
    
    @Query("SELECT o FROM Order o WHERE o.status IN ('EN_ATTENTE', 'CONFIRME', 'EN_PREPARATION') ORDER BY o.createdAt ASC")
    List<Order> findPendingOrders();
    
    @Query("SELECT o FROM Order o WHERE o.status = 'EN_ATTENTE' AND o.createdAt < :cutoffDate")
    List<Order> findOldPendingOrders(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    @Query("SELECT EXTRACT(MONTH FROM o.createdAt) as month, COUNT(o) as count " +
           "FROM Order o WHERE EXTRACT(YEAR FROM o.createdAt) = :year " +
           "GROUP BY EXTRACT(MONTH FROM o.createdAt) ORDER BY month")
    List<Object[]> getMonthlyOrderStats(@Param("year") int year);
    
    @Query("SELECT EXTRACT(MONTH FROM o.deliveredAt) as month, SUM(o.totalAmount) as revenue " +
           "FROM Order o WHERE o.status = 'LIVRE' AND EXTRACT(YEAR FROM o.deliveredAt) = :year " +
           "GROUP BY EXTRACT(MONTH FROM o.deliveredAt) ORDER BY month")
    List<Object[]> getMonthlyRevenueStats(@Param("year") int year);
    
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = :status")
    BigDecimal sumTotalAmountByStatus(@Param("status") OrderStatus status);
}