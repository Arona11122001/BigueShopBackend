package arona.commerce.vente.bigueshop.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import arona.commerce.vente.bigueshop.dto.ApiResponse;
import arona.commerce.vente.bigueshop.dto.CreateOrderRequest;
import arona.commerce.vente.bigueshop.model.Order;
import arona.commerce.vente.bigueshop.model.OrderStatus;
import arona.commerce.vente.bigueshop.service.AuthService;
import arona.commerce.vente.bigueshop.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Contrôleur pour la gestion des commandes
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Commandes", description = "API pour la gestion des commandes")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private AuthService authService;

    @PostMapping
    @Operation(summary = "Créer une commande", description = "Crée une nouvelle commande à partir du panier")
    public ResponseEntity<ApiResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Long userId = null;
        try {
            userId = authService.getCurrentUserId();
        } catch (Exception e) {
            // L'utilisateur n'est pas authentifié, utiliser null
            userId = null;
        }
        Order order = orderService.createOrderFromCart(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Commande créée avec succès", order));
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
    @Operation(summary = "Mes commandes", description = "Récupère les commandes de l'utilisateur connecté")
    public ResponseEntity<ApiResponse> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Long userId = authService.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orders = orderService.getUserOrders(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Vos commandes", orders));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
    @Operation(summary = "Détails d'une commande", description = "Récupère les détails d'une commande")
    public ResponseEntity<ApiResponse> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        
        // Vérifier les droits d'accès pour les clients
        if (!authService.isCurrentUserAdmin()) {
            Long userId = authService.getCurrentUserId();
            if (!orderService.canUserViewOrder(userId, id)) {
                return ResponseEntity.status(403)
                    .body(ApiResponse.error("Accès non autorisé à cette commande"));
            }
        }
        
        return ResponseEntity.ok(ApiResponse.success("Détails de la commande", order));
    }

    @GetMapping("/number/{orderNumber}")
    @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
    @Operation(summary = "Commande par numéro", description = "Récupère une commande par son numéro")
    public ResponseEntity<ApiResponse> getOrderByNumber(@PathVariable String orderNumber) {
        Order order = orderService.getOrderByNumber(orderNumber);
        
        // Vérifier les droits d'accès pour les clients
        if (!authService.isCurrentUserAdmin()) {
            Long userId = authService.getCurrentUserId();
            if (!orderService.canUserViewOrder(userId, order.getId())) {
                return ResponseEntity.status(403)
                    .body(ApiResponse.error("Accès non autorisé à cette commande"));
            }
        }
        
        return ResponseEntity.ok(ApiResponse.success("Détails de la commande", order));
    }

    @GetMapping("/by-number/{orderNumber}")
    @Operation(summary = "Commande par numéro (Public)", description = "Récupère une commande par son numéro pour les utilisateurs anonymes")
    public ResponseEntity<ApiResponse> getOrderByNumberPublic(@PathVariable String orderNumber) {
        try {
            Order order = orderService.getOrderByNumber(orderNumber);
            return ResponseEntity.ok(ApiResponse.success("Détails de la commande", order));
        } catch (Exception e) {
            return ResponseEntity.status(404)
                .body(ApiResponse.error("Commande non trouvée"));
        }
    }

    // === ENDPOINTS ADMINISTRATEUR ===

    @GetMapping("/all")
    // @PreAuthorize("hasRole('ADMIN')") // Temporairement désactivé pour les tests
    @Operation(summary = "Toutes les commandes (Admin)", description = "Récupère toutes les commandes")
    public ResponseEntity<ApiResponse> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orders = orderService.getAllOrders(pageable);
        return ResponseEntity.ok(ApiResponse.success("Toutes les commandes", orders));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Commandes par statut", description = "Récupère les commandes par statut")
    public ResponseEntity<ApiResponse> getOrdersByStatus(
            @PathVariable OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());
        Page<Order> orders = orderService.getOrdersByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success("Commandes " + status.getDisplayName(), orders));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Commandes en attente", description = "Récupère les commandes en attente de traitement")
    public ResponseEntity<ApiResponse> getPendingOrders() {
        List<Order> orders = orderService.getPendingOrders();
        return ResponseEntity.ok(ApiResponse.success("Commandes en attente", orders));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Rechercher des commandes", description = "Recherche des commandes par mot-clé")
    public ResponseEntity<ApiResponse> searchOrders(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders = orderService.searchOrders(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", orders));
    }

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Confirmer une commande", description = "Confirme une commande en attente")
    public ResponseEntity<ApiResponse> confirmOrder(@PathVariable Long id) {
        Order order = orderService.confirmOrder(id);
        return ResponseEntity.ok(ApiResponse.success("Commande confirmée", order));
    }

    @PutMapping("/{id}/prepare")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Marquer en préparation", description = "Marque une commande comme en préparation")
    public ResponseEntity<ApiResponse> markAsInPreparation(@PathVariable Long id) {
        Order order = orderService.markAsInPreparation(id);
        return ResponseEntity.ok(ApiResponse.success("Commande en préparation", order));
    }

    @PutMapping("/{id}/ready")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Marquer prête à livrer", description = "Marque une commande comme prête à livrer")
    public ResponseEntity<ApiResponse> markAsReadyToShip(@PathVariable Long id) {
        Order order = orderService.markAsReadyToShip(id);
        return ResponseEntity.ok(ApiResponse.success("Commande prête à livrer", order));
    }

    @PutMapping("/{id}/deliver")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Marquer livrée", description = "Marque une commande comme livrée")
    public ResponseEntity<ApiResponse> markAsDelivered(@PathVariable Long id) {
        Order order = orderService.markAsDelivered(id);
        return ResponseEntity.ok(ApiResponse.success("Commande livrée", order));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Annuler une commande", description = "Annule une commande")
    public ResponseEntity<ApiResponse> cancelOrder(@PathVariable Long id, @RequestParam String reason) {
        Order order = orderService.cancelOrder(id, reason);
        return ResponseEntity.ok(ApiResponse.success("Commande annulée", order));
    }

    @PutMapping("/{id}/paid")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Marquer comme payée", description = "Marque une commande comme payée")
    public ResponseEntity<ApiResponse> markAsPaid(@PathVariable Long id) {
        Order order = orderService.markAsPaid(id);
        return ResponseEntity.ok(ApiResponse.success("Commande marquée comme payée", order));
    }

    @PutMapping("/{id}/status")
    // @PreAuthorize("hasRole('ADMIN')") // Temporairement désactivé pour les tests
    @Operation(summary = "Mettre à jour le statut", description = "Met à jour le statut d'une commande")
    public ResponseEntity<ApiResponse> updateOrderStatus(@PathVariable Long id, @RequestBody UpdateStatusRequest request) {
        Order order = orderService.updateOrderStatus(id, request.getStatus());
        return ResponseEntity.ok(ApiResponse.success("Statut mis à jour", order));
    }

    @PutMapping("/{id}/notes")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ajouter des notes", description = "Ajoute des notes administrateur à une commande")
    public ResponseEntity<ApiResponse> addAdminNotes(@PathVariable Long id, @RequestParam String notes) {
        Order order = orderService.addAdminNotes(id, notes);
        return ResponseEntity.ok(ApiResponse.success("Notes ajoutées", order));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Statistiques des commandes", description = "Récupère les statistiques des commandes")
    public ResponseEntity<ApiResponse> getOrderStats() {
        OrderStats stats = new OrderStats();
        
        stats.setPendingCount(orderService.countOrdersByStatus(OrderStatus.EN_ATTENTE));
        stats.setConfirmedCount(orderService.countOrdersByStatus(OrderStatus.CONFIRME));
        stats.setInPreparationCount(orderService.countOrdersByStatus(OrderStatus.EN_PREPARATION));
        stats.setReadyToShipCount(orderService.countOrdersByStatus(OrderStatus.PRET_A_LIVRER));
        stats.setDeliveredCount(orderService.countOrdersByStatus(OrderStatus.LIVRE));
        stats.setCancelledCount(orderService.countOrdersByStatus(OrderStatus.ANNULE));
        
        stats.setTotalRevenue(orderService.getTotalRevenue());
        stats.setAverageOrderValue(orderService.getAverageOrderValue());
        
        // Statistiques du mois en cours
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfMonth = startOfMonth.plusMonths(1).minusSeconds(1);
        stats.setCurrentMonthOrders(orderService.countOrdersByPeriod(startOfMonth, endOfMonth));
        stats.setCurrentMonthRevenue(orderService.getRevenueByPeriod(startOfMonth, endOfMonth));
        
        return ResponseEntity.ok(ApiResponse.success("Statistiques des commandes", stats));
    }

    @GetMapping("/stats/monthly/{year}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Statistiques mensuelles", description = "Récupère les statistiques mensuelles pour une année")
    public ResponseEntity<ApiResponse> getMonthlyStats(@PathVariable int year) {
        List<Object[]> orderStats = orderService.getMonthlyOrderStats(year);
        List<Object[]> revenueStats = orderService.getMonthlyRevenueStats(year);
        
        MonthlyStats stats = new MonthlyStats();
        stats.setYear(year);
        stats.setOrderStats(orderStats);
        stats.setRevenueStats(revenueStats);
        
        return ResponseEntity.ok(ApiResponse.success("Statistiques mensuelles", stats));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une commande", description = "Modifie le contenu d'une commande (articles et quantités)")
    public ResponseEntity<ApiResponse> updateOrder(@PathVariable Long id, @Valid @RequestBody arona.commerce.vente.bigueshop.dto.UpdateOrderRequest request) {
        try {
            // Vérifier que l'utilisateur peut modifier cette commande
            Long userId = null;
            try {
                userId = authService.getCurrentUserId();
            } catch (Exception e) {
                // Utilisateur non authentifié - sera géré par le service
            }
            
            Order updatedOrder = orderService.updateOrder(id, request, userId);
            return ResponseEntity.ok(ApiResponse.success("Commande modifiée avec succès", updatedOrder));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Une erreur interne s'est produite lors de la modification de la commande"));
        }
    }

    /**
     * Classe interne pour les statistiques des commandes
     */
    public static class OrderStats {
        private long pendingCount;
        private long confirmedCount;
        private long inPreparationCount;
        private long readyToShipCount;
        private long deliveredCount;
        private long cancelledCount;
        private java.math.BigDecimal totalRevenue;
        private java.math.BigDecimal averageOrderValue;
        private long currentMonthOrders;
        private java.math.BigDecimal currentMonthRevenue;

        // Getters et Setters
        public long getPendingCount() { return pendingCount; }
        public void setPendingCount(long pendingCount) { this.pendingCount = pendingCount; }
        
        public long getConfirmedCount() { return confirmedCount; }
        public void setConfirmedCount(long confirmedCount) { this.confirmedCount = confirmedCount; }
        
        public long getInPreparationCount() { return inPreparationCount; }
        public void setInPreparationCount(long inPreparationCount) { this.inPreparationCount = inPreparationCount; }
        
        public long getReadyToShipCount() { return readyToShipCount; }
        public void setReadyToShipCount(long readyToShipCount) { this.readyToShipCount = readyToShipCount; }
        
        public long getDeliveredCount() { return deliveredCount; }
        public void setDeliveredCount(long deliveredCount) { this.deliveredCount = deliveredCount; }
        
        public long getCancelledCount() { return cancelledCount; }
        public void setCancelledCount(long cancelledCount) { this.cancelledCount = cancelledCount; }
        
        public java.math.BigDecimal getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(java.math.BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
        
        public java.math.BigDecimal getAverageOrderValue() { return averageOrderValue; }
        public void setAverageOrderValue(java.math.BigDecimal averageOrderValue) { this.averageOrderValue = averageOrderValue; }
        
        public long getCurrentMonthOrders() { return currentMonthOrders; }
        public void setCurrentMonthOrders(long currentMonthOrders) { this.currentMonthOrders = currentMonthOrders; }
        
        public java.math.BigDecimal getCurrentMonthRevenue() { return currentMonthRevenue; }
        public void setCurrentMonthRevenue(java.math.BigDecimal currentMonthRevenue) { this.currentMonthRevenue = currentMonthRevenue; }
    }

    /**
     * Classe interne pour les statistiques mensuelles
     */
    public static class MonthlyStats {
        private int year;
        private List<Object[]> orderStats;
        private List<Object[]> revenueStats;

        // Getters et Setters
        public int getYear() { return year; }
        public void setYear(int year) { this.year = year; }
        
        public List<Object[]> getOrderStats() { return orderStats; }
        public void setOrderStats(List<Object[]> orderStats) { this.orderStats = orderStats; }
        
        public List<Object[]> getRevenueStats() { return revenueStats; }
        public void setRevenueStats(List<Object[]> revenueStats) { this.revenueStats = revenueStats; }
    }

    /**
     * Classe interne pour la mise à jour du statut
     */
    public static class UpdateStatusRequest {
        private OrderStatus status;

        public OrderStatus getStatus() { return status; }
        public void setStatus(OrderStatus status) { this.status = status; }
    }
}