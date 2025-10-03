package arona.commerce.vente.bigueshop.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import arona.commerce.vente.bigueshop.dto.ApiResponse;
import arona.commerce.vente.bigueshop.service.OrderService;
import arona.commerce.vente.bigueshop.service.ProductService;
import arona.commerce.vente.bigueshop.service.CategoryService;
import arona.commerce.vente.bigueshop.service.UserService;
import arona.commerce.vente.bigueshop.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;
import arona.commerce.vente.bigueshop.model.Order;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class StatsController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getDashboardStats() {
        try {
            DashboardStats stats = new DashboardStats();
            
            // Statistiques principales
            stats.setTotalOrders(orderService.countAll());
            stats.setTotalRevenue(orderService.getDeliveredOrdersRevenue());
            stats.setTotalProducts(productService.countActiveProducts());
            
            // Répartition par catégorie
            List<CategoryProductCount> categoryDistribution = productService.getProductCountByCategory()
                .stream()
                .map(result -> new CategoryProductCount((String) result[0], (Long) result[1]))
                .collect(Collectors.toList());
            stats.setCategoryDistribution(categoryDistribution);
            
            // 5 dernières commandes
            List<RecentOrder> recentOrders = orderService.getRecentOrders(5)
                .stream()
                .map(RecentOrder::new)
                .collect(Collectors.toList());
            stats.setRecentOrders(recentOrders);
            
            return ResponseEntity.ok(ApiResponse.success("Statistiques du dashboard", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Erreur lors du calcul des statistiques: " + e.getMessage()));
        }
    }

    @GetMapping("/category-distribution")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getCategoryDistribution() {
        try {
            List<Object[]> distribution = productService.getProductCountByCategory();
            return ResponseEntity.ok(ApiResponse.success("Distribution des produits par catégorie", distribution));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Erreur lors du calcul de la distribution: " + e.getMessage()));
        }
    }

    // Classes DTO pour les statistiques
    public static class DashboardStats {
        private long totalOrders;
        private BigDecimal totalRevenue;
        private long totalProducts;
        private List<CategoryProductCount> categoryDistribution;
        private List<RecentOrder> recentOrders;

        // Constructeurs
        public DashboardStats() {}

        // Getters et setters
        public long getTotalOrders() { return totalOrders; }
        public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }

        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

        public long getTotalProducts() { return totalProducts; }
        public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }

        public List<CategoryProductCount> getCategoryDistribution() { return categoryDistribution; }
        public void setCategoryDistribution(List<CategoryProductCount> categoryDistribution) { this.categoryDistribution = categoryDistribution; }

        public List<RecentOrder> getRecentOrders() { return recentOrders; }
        public void setRecentOrders(List<RecentOrder> recentOrders) { this.recentOrders = recentOrders; }
    }

    public static class CategoryProductCount {
        private String name;
        private long count;

        public CategoryProductCount() {}
        
        public CategoryProductCount(String name, long count) {
            this.name = name;
            this.count = count;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }
    }

    public static class RecentOrder {
        private Long id;
        private String orderNumber;
        private String customerName;
        private BigDecimal totalAmount;
        private String status;
        private LocalDateTime createdAt;

        public RecentOrder() {}

        public RecentOrder(Order order) {
            this.id = order.getId();
            this.orderNumber = order.getOrderNumber();
            this.customerName = order.getUser() != null ? order.getUser().getFirstName() + " " + order.getUser().getLastName() : "Client anonyme";
            this.totalAmount = order.getTotalAmount();
            this.status = order.getStatus().name();
            this.createdAt = order.getCreatedAt();
        }

        // Getters et setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }

        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
}