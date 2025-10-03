package arona.commerce.vente.bigueshop.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import arona.commerce.vente.bigueshop.dto.CreateOrderRequest;
import arona.commerce.vente.bigueshop.dto.UpdateOrderRequest;
import arona.commerce.vente.bigueshop.exception.BusinessException;
import arona.commerce.vente.bigueshop.exception.ResourceNotFoundException;
import arona.commerce.vente.bigueshop.model.Order;
import arona.commerce.vente.bigueshop.model.OrderItem;
import arona.commerce.vente.bigueshop.model.OrderStatus;
import arona.commerce.vente.bigueshop.model.Product;
import arona.commerce.vente.bigueshop.model.User;
import arona.commerce.vente.bigueshop.repository.OrderRepository;
import arona.commerce.vente.bigueshop.repository.OrderItemRepository;

/**
 * Service pour la gestion des commandes
 */
@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ProductService productService;

    /**
     * Créer une commande à partir du panier
     */
    public Order createOrderFromCart(Long userId, CreateOrderRequest request) {
        System.out.println("DEBUG: createOrderFromCart called with userId=" + userId);
        System.out.println("DEBUG: request.getItems()=" + (request.getItems() != null ? request.getItems().size() : "null"));
        
        User user = null;
        
        // Gérer les utilisateurs authentifiés et anonymes
        if (userId != null) {
            System.out.println("DEBUG: Utilisateur authentifié, userId=" + userId);
            user = userService.getUserById(userId);
        } else {
            System.out.println("DEBUG: Utilisateur anonyme");
            // Utiliser l'utilisateur anonyme par défaut pour les commandes sans authentification
            user = userService.getOrCreateAnonymousUser();
        }
        
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        // Toujours utiliser les items de la requête (frontend gère le panier)
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException("Aucun article dans la commande");
        }
        
        // Convertir les OrderItemRequest en OrderItems
        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            Product product = productService.getProductById(itemRequest.getProductId());
            
            // Vérifier le stock
            if (product.getStock() < itemRequest.getQuantity()) {
                throw new BusinessException("Stock insuffisant pour " + product.getName());
            }
            
            OrderItem orderItem = new OrderItem(
                product,
                itemRequest.getQuantity(),
                itemRequest.getPrice(),
                itemRequest.getSelectedSize(),
                itemRequest.getSelectedColor()
            );
            orderItems.add(orderItem);
            totalAmount = totalAmount.add(orderItem.getTotalPrice());
            
            // Diminuer le stock
            productService.decreaseStock(product.getId(), itemRequest.getQuantity());
        }
        
        // Créer la commande
        Order order = new Order();
        order.setUser(user);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setDeliveryFirstName(request.getDeliveryFirstName());
        order.setDeliveryLastName(request.getDeliveryLastName());
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setDeliveryCity(request.getDeliveryCity());
        order.setDeliveryPostalCode(request.getDeliveryPostalCode());
        order.setDeliveryCountry(request.getDeliveryCountry());
        order.setDeliveryPhoneNumber(request.getDeliveryPhoneNumber());
        order.setDeliveryEmail(request.getDeliveryEmail());
        order.setCustomerNotes(request.getCustomerNotes());
        
        // Ajouter les articles à la commande
        for (OrderItem orderItem : orderItems) {
            order.addOrderItem(orderItem);
        }
        
        order.setTotalAmount(totalAmount);
        
        // Sauvegarder la commande
        System.out.println("DEBUG: Avant sauvegarde - order.getUser().getId(): " + (order.getUser() != null ? order.getUser().getId() : "null"));
        Order savedOrder = orderRepository.save(order);
        System.out.println("DEBUG: Après sauvegarde - savedOrder.getUser().getId(): " + (savedOrder.getUser() != null ? savedOrder.getUser().getId() : "null"));
        
        // Vider le panier côté serveur seulement pour les utilisateurs authentifiés
        if (userId != null) {
            try {
                cartService.clearCart(userId);
            } catch (Exception e) {
                // Ignorer les erreurs de panier, la commande est déjà créée
                System.out.println("Erreur lors du vidage du panier: " + e.getMessage());
            }
        }
        
        return savedOrder;
    }

    /**
     * Obtenir toutes les commandes avec pagination
     */
    public Page<Order> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    /**
     * Obtenir les commandes d'un utilisateur
     */
    public List<Order> getUserOrders(Long userId) {
        User user = userService.getUserById(userId);
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    /**
     * Obtenir les commandes d'un utilisateur avec pagination
     */
    public Page<Order> getUserOrders(Long userId, Pageable pageable) {
        User user = userService.getUserById(userId);
        return orderRepository.findByUser(user, pageable);
    }

    /**
     * Obtenir une commande par ID
     */
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
    }

    /**
     * Obtenir une commande par numéro
     */
    public Order getOrderByNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Order", "orderNumber", orderNumber));
    }

    /**
     * Obtenir les commandes par statut
     */
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatusOrderByCreatedAtAsc(status);
    }

    /**
     * Obtenir les commandes par statut avec pagination
     */
    public Page<Order> getOrdersByStatus(OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable);
    }

    /**
     * Obtenir les commandes en attente
     */
    public List<Order> getPendingOrders() {
        return orderRepository.findPendingOrders();
    }

    /**
     * Rechercher des commandes
     */
    public Page<Order> searchOrders(String keyword, Pageable pageable) {
        return orderRepository.searchOrders(keyword, pageable);
    }

    /**
     * Obtenir les commandes par période
     */
    public List<Order> getOrdersByPeriod(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByCreatedAtBetween(startDate, endDate);
    }

    /**
     * Confirmer une commande
     */
    public Order confirmOrder(Long id) {
        Order order = getOrderById(id);
        
        if (order.getStatus() != OrderStatus.EN_ATTENTE) {
            throw new BusinessException("Seules les commandes en attente peuvent être confirmées");
        }
        
        order.setStatus(OrderStatus.CONFIRME);
        return orderRepository.save(order);
    }

    /**
     * Marquer une commande comme en préparation
     */
    public Order markAsInPreparation(Long id) {
        Order order = getOrderById(id);
        
        if (order.getStatus() != OrderStatus.CONFIRME) {
            throw new BusinessException("Seules les commandes confirmées peuvent être mises en préparation");
        }
        
        order.setStatus(OrderStatus.EN_PREPARATION);
        return orderRepository.save(order);
    }

    /**
     * Marquer une commande comme prête à livrer
     */
    public Order markAsReadyToShip(Long id) {
        Order order = getOrderById(id);
        
        if (order.getStatus() != OrderStatus.EN_PREPARATION) {
            throw new BusinessException("Seules les commandes en préparation peuvent être marquées comme prêtes à livrer");
        }
        
        order.setStatus(OrderStatus.PRET_A_LIVRER);
        return orderRepository.save(order);
    }

    /**
     * Marquer une commande comme livrée
     */
    public Order markAsDelivered(Long id) {
        Order order = getOrderById(id);
        
        if (order.getStatus() != OrderStatus.PRET_A_LIVRER) {
            throw new BusinessException("Seules les commandes prêtes à livrer peuvent être marquées comme livrées");
        }
        
        order.setStatus(OrderStatus.LIVRE);
        return orderRepository.save(order);
    }

    /**
     * Annuler une commande
     */
    public Order cancelOrder(Long id, String reason) {
        Order order = getOrderById(id);
        
        if (!order.canBeCancelled()) {
            throw new BusinessException("Cette commande ne peut plus être annulée");
        }
        
        // Remettre les articles en stock
        for (OrderItem orderItem : order.getOrderItems()) {
            productService.increaseStock(orderItem.getProduct().getId(), orderItem.getQuantity());
        }
        
        order.setStatus(OrderStatus.ANNULE);
        order.setCancellationReason(reason);
        return orderRepository.save(order);
    }

    /**
     * Marquer une commande comme payée
     */
    public Order markAsPaid(Long id) {
        Order order = getOrderById(id);
        order.setPaid(true);
        return orderRepository.save(order);
    }

    /**
     * Ajouter des notes administrateur
     */
    public Order addAdminNotes(Long id, String notes) {
        Order order = getOrderById(id);
        order.setAdminNotes(notes);
        return orderRepository.save(order);
    }

    /**
     * Compter les commandes par statut
     */
    public long countOrdersByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    /**
     * Obtenir le chiffre d'affaires total
     */
    public BigDecimal getTotalRevenue() {
        BigDecimal revenue = orderRepository.getTotalRevenue();
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    /**
     * Obtenir le chiffre d'affaires par période
     */
    public BigDecimal getRevenueByPeriod(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal revenue = orderRepository.getRevenueByPeriod(startDate, endDate);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    /**
     * Obtenir la valeur moyenne des commandes
     */
    public BigDecimal getAverageOrderValue() {
        BigDecimal avgValue = orderRepository.getAverageOrderValue();
        return avgValue != null ? avgValue : BigDecimal.ZERO;
    }

    /**
     * Obtenir les statistiques mensuelles des commandes
     */
    public List<Object[]> getMonthlyOrderStats(int year) {
        return orderRepository.getMonthlyOrderStats(year);
    }

    /**
     * Obtenir les statistiques mensuelles du chiffre d'affaires
     */
    public List<Object[]> getMonthlyRevenueStats(int year) {
        return orderRepository.getMonthlyRevenueStats(year);
    }

    /**
     * Compter les commandes par période
     */
    public long countOrdersByPeriod(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.countOrdersByPeriod(startDate, endDate);
    }

    /**
     * Obtenir les commandes anciennes en attente
     */
    public List<Order> getOldPendingOrders(int daysOld) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        return orderRepository.findOldPendingOrders(cutoffDate);
    }

    /**
     * Vérifier si un utilisateur peut voir une commande
     */
    public boolean canUserViewOrder(Long userId, Long orderId) {
        Order order = getOrderById(orderId);
        return order.getUser().getId().equals(userId);
    }

    /**
     * Mettre à jour le statut d'une commande
     */
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = getOrderById(orderId);
        
        OrderStatus oldStatus = order.getStatus();
        order.setStatus(newStatus);
        
        // Mettre à jour les timestamps selon le nouveau statut
        LocalDateTime now = LocalDateTime.now();
        switch (newStatus) {
            case CONFIRME:
                order.setConfirmedAt(now);
                break;
            case EN_PREPARATION:
                order.setPreparedAt(now);
                break;
            case PRET_A_LIVRER:
                if (order.getPreparedAt() == null) {
                    order.setPreparedAt(now);
                }
                order.setShippedAt(now); // Prêt à livrer = expédié
                break;
            case LIVRE:
                order.setDeliveredAt(now);
                break;
            case ANNULE:
                order.setCancelledAt(now);
                break;
            default:
                break;
        }
        
        return orderRepository.save(order);
    }

    /**
     * Compter toutes les commandes
     */
    public long countAll() {
        return orderRepository.count();
    }

    /**
     * Vérifier l'existence d'une commande
     */
    public boolean existsById(Long id) {
        return orderRepository.existsById(id);
    }

    /**
     * Obtenir le revenu des commandes livrées uniquement
     */
    public BigDecimal getDeliveredOrdersRevenue() {
        return orderRepository.sumTotalAmountByStatus(OrderStatus.LIVRE);
    }

    /**
     * Obtenir les N dernières commandes
     */
    public List<Order> getRecentOrders(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        return orderRepository.findAll(pageable).getContent();
    }

    /**
     * Modifier une commande existante
     */
    public Order updateOrder(Long orderId, UpdateOrderRequest request, Long userId) {
        // Récupérer la commande
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée"));

        // Vérifier que la commande peut être modifiée
        if (order.getStatus() != OrderStatus.EN_ATTENTE && order.getStatus() != OrderStatus.CONFIRME) {
            throw new BusinessException("Cette commande ne peut plus être modifiée (statut: " + order.getStatus() + ")");
        }

        // Vérifier les permissions (si utilisateur connecté, vérifier qu'il possède la commande)
        if (userId != null && order.getUser() != null && !order.getUser().getId().equals(userId)) {
            throw new BusinessException("Vous n'êtes pas autorisé à modifier cette commande");
        }

        // Supprimer tous les anciens articles de la base de données
        List<OrderItem> existingItems = orderItemRepository.findByOrder(order);
        if (!existingItems.isEmpty()) {
            orderItemRepository.deleteAll(existingItems);
            // Forcer la synchronisation pour éviter les problèmes de cache
            orderItemRepository.flush();
        }
        
        // Vider la collection dans l'entité
        order.getOrderItems().clear();

        // Ajouter les nouveaux articles
        List<OrderItem> newItems = new ArrayList<>();
        BigDecimal calculatedTotal = BigDecimal.ZERO;

        for (UpdateOrderRequest.OrderItemUpdate itemUpdate : request.getOrderItems()) {
            // Vérifier que le produit existe et est disponible
            Product product = productService.getProductById(itemUpdate.getProductId());
            if (!product.isActive()) {
                throw new BusinessException("Le produit " + product.getName() + " n'est plus disponible");
            }

            // Vérifier le stock
            if (product.getStock() < itemUpdate.getQuantity()) {
                throw new BusinessException("Stock insuffisant pour " + product.getName() + 
                    " (demandé: " + itemUpdate.getQuantity() + ", disponible: " + product.getStock() + ")");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            // Pas besoin de setProductName car c'est calculé dynamiquement via getProductName()
            orderItem.setQuantity(itemUpdate.getQuantity());
            orderItem.setPrice(itemUpdate.getPrice());
            orderItem.setSelectedSize(itemUpdate.getSelectedSize());
            orderItem.setSelectedColor(itemUpdate.getSelectedColor());

            newItems.add(orderItem);
            calculatedTotal = calculatedTotal.add(itemUpdate.getPrice().multiply(BigDecimal.valueOf(itemUpdate.getQuantity())));
        }

        // Vérifier que le total calculé correspond au total fourni
        if (calculatedTotal.compareTo(request.getTotalAmount()) != 0) {
            throw new BusinessException("Le total calculé (" + calculatedTotal + 
                ") ne correspond pas au total fourni (" + request.getTotalAmount() + ")");
        }

        // Ajouter les nouveaux articles à la commande
        order.getOrderItems().addAll(newItems);
        order.setTotalAmount(request.getTotalAmount());
        order.setUpdatedAt(LocalDateTime.now());

        // Sauvegarder
        return orderRepository.save(order);
    }
}