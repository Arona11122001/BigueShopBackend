package arona.commerce.vente.bigueshop.controller;

import arona.commerce.vente.bigueshop.dto.ApiResponse;
import arona.commerce.vente.bigueshop.dto.CreateProductRequest;
import arona.commerce.vente.bigueshop.dto.UpdateProductRequest;
import arona.commerce.vente.bigueshop.dto.ProductDTO;
import arona.commerce.vente.bigueshop.model.Product;
import arona.commerce.vente.bigueshop.util.DTOMapper;

import arona.commerce.vente.bigueshop.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contrôleur pour la gestion des produits
 */
@RestController
@RequestMapping("/api/products")
@Tag(name = "Produits", description = "API pour la gestion des produits")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    @Operation(summary = "Obtenir tous les produits", description = "Récupère la liste des produits actifs avec pagination")
    public ResponseEntity<ApiResponse> getAllActiveProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Product> products = productService.getActiveProducts(pageable);
        Page<ProductDTO> productDTOs = products.map(DTOMapper::toProductDTO);
        return ResponseEntity.ok(ApiResponse.success("Liste des produits", productDTOs));
    }

    @GetMapping("/all")
    // @PreAuthorize("hasRole('ADMIN')") // Temporairement désactivé pour diagnostic
    @Operation(summary = "Obtenir tous les produits (Admin)", description = "Récupère tous les produits (actifs et inactifs)")
    public ResponseEntity<ApiResponse> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.getAllProducts(pageable);
        Page<ProductDTO> productDTOs = products.map(DTOMapper::toProductDTO);
        return ResponseEntity.ok(ApiResponse.success("Liste complète des produits", productDTOs));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un produit", description = "Récupère un produit par son ID")
    public ResponseEntity<ApiResponse> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        ProductDTO productDTO = DTOMapper.toProductDTO(product);
        return ResponseEntity.ok(ApiResponse.success("Détails du produit", productDTO));
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Produits par catégorie", description = "Récupère les produits d'une catégorie")
    public ResponseEntity<ApiResponse> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.getProductsByCategory(categoryId, pageable);
        Page<ProductDTO> productDTOs = products.map(DTOMapper::toProductDTO);
        return ResponseEntity.ok(ApiResponse.success("Produits de la catégorie", productDTOs));
    }

    @GetMapping("/featured")
    @Operation(summary = "Produits en vedette", description = "Récupère les produits en vedette")
    public ResponseEntity<ApiResponse> getFeaturedProducts() {
        List<Product> products = productService.getFeaturedProducts();
        List<ProductDTO> productDTOs = products.stream().map(DTOMapper::toProductDTO).toList();
        return ResponseEntity.ok(ApiResponse.success("Produits en vedette", productDTOs));
    }

    @GetMapping("/recent")
    @Operation(summary = "Produits récents", description = "Récupère les produits récents")
    public ResponseEntity<ApiResponse> getRecentProducts(@RequestParam(defaultValue = "10") int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Product> products = productService.getRecentProducts(pageable);
        return ResponseEntity.ok(ApiResponse.success("Produits récents", products));
    }

    @GetMapping("/bestsellers")
    @Operation(summary = "Produits les plus vendus", description = "Récupère les produits les plus vendus")
    public ResponseEntity<ApiResponse> getBestSellerProducts(@RequestParam(defaultValue = "10") int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Product> products = productService.getBestSellerProducts(pageable);
        return ResponseEntity.ok(ApiResponse.success("Produits les plus vendus", products));
    }

    @GetMapping("/search")
    @Operation(summary = "Rechercher des produits", description = "Recherche des produits par mot-clé")
    public ResponseEntity<ApiResponse> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.searchActiveProducts(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", products));
    }

    @GetMapping("/filter")
    @Operation(summary = "Filtrer les produits", description = "Filtre les produits selon plusieurs critères")
    public ResponseEntity<ApiResponse> filterProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String size,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, pageSize, sort);
        
        Page<Product> products = productService.getProductsWithFilters(
            categoryId, minPrice, maxPrice, size, color, keyword, pageable);
        Page<ProductDTO> productDTOs = products.map(DTOMapper::toProductDTO);
        return ResponseEntity.ok(ApiResponse.success("Produits filtrés", productDTOs));
    }

    @GetMapping("/price-range")
    @Operation(summary = "Obtenir la gamme de prix", description = "Récupère les prix minimum et maximum")
    public ResponseEntity<ApiResponse> getPriceRange() {
        BigDecimal minPrice = productService.getMinPrice();
        BigDecimal maxPrice = productService.getMaxPrice();
        
        PriceRange priceRange = new PriceRange();
        priceRange.setMinPrice(minPrice);
        priceRange.setMaxPrice(maxPrice);
        
        return ResponseEntity.ok(ApiResponse.success("Gamme de prix", priceRange));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer un produit", description = "Crée un nouveau produit")
    public ResponseEntity<ApiResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        Product createdProduct = productService.createProduct(request);
        ProductDTO productDTO = DTOMapper.toProductDTO(createdProduct);
        return ResponseEntity.ok(ApiResponse.success("Produit créé avec succès", productDTO));
    }

    @PutMapping("/{id}")
    // @PreAuthorize("hasRole('ADMIN')") // Temporairement désactivé pour diagnostic
    @Operation(summary = "Modifier un produit", description = "Modifie un produit existant")
    public ResponseEntity<ApiResponse> updateProduct(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        Product updatedProduct = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.success("Produit modifié avec succès", updatedProduct));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activer un produit", description = "Active un produit")
    public ResponseEntity<ApiResponse> activateProduct(@PathVariable Long id) {
        Product product = productService.activateProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Produit activé", product));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Désactiver un produit", description = "Désactive un produit")
    public ResponseEntity<ApiResponse> deactivateProduct(@PathVariable Long id) {
        Product product = productService.deactivateProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Produit désactivé", product));
    }

    @PutMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Mettre à jour le stock", description = "Met à jour le stock d'un produit")
    public ResponseEntity<ApiResponse> updateStock(@PathVariable Long id, @RequestParam int stock) {
        Product product = productService.updateStock(id, stock);
        return ResponseEntity.ok(ApiResponse.success("Stock mis à jour", product));
    }

    @PutMapping("/{id}/featured")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Mettre en vedette", description = "Met un produit en vedette ou retire de la vedette")
    public ResponseEntity<ApiResponse> setFeatured(@PathVariable Long id, @RequestParam boolean featured) {
        Product product = productService.setFeatured(id, featured);
        String message = featured ? "Produit mis en vedette" : "Produit retiré de la vedette";
        return ResponseEntity.ok(ApiResponse.success(message, product));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un produit", description = "Supprime un produit")
    public ResponseEntity<ApiResponse> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Produit supprimé avec succès"));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Produits en stock faible", description = "Récupère les produits avec un stock faible")
    public ResponseEntity<ApiResponse> getLowStockProducts(@RequestParam(defaultValue = "10") int threshold) {
        List<Product> products = productService.getLowStockProducts(threshold);
        return ResponseEntity.ok(ApiResponse.success("Produits en stock faible", products));
    }

    @GetMapping("/out-of-stock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Produits en rupture", description = "Récupère les produits en rupture de stock")
    public ResponseEntity<ApiResponse> getOutOfStockProducts() {
        List<Product> products = productService.getOutOfStockProducts();
        return ResponseEntity.ok(ApiResponse.success("Produits en rupture de stock", products));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Statistiques des produits", description = "Récupère les statistiques des produits")
    public ResponseEntity<ApiResponse> getProductStats() {
        long activeCount = productService.countActiveProducts();
        long availableCount = productService.countAvailableProducts();
        
        ProductStats stats = new ProductStats();
        stats.setActiveCount(activeCount);
        stats.setAvailableCount(availableCount);
        stats.setOutOfStockCount(activeCount - availableCount);
        
        return ResponseEntity.ok(ApiResponse.success("Statistiques des produits", stats));
    }

    /**
     * Classe interne pour la gamme de prix
     */
    public static class PriceRange {
        private BigDecimal minPrice;
        private BigDecimal maxPrice;

        // Getters et Setters
        public BigDecimal getMinPrice() {
            return minPrice;
        }

        public void setMinPrice(BigDecimal minPrice) {
            this.minPrice = minPrice;
        }

        public BigDecimal getMaxPrice() {
            return maxPrice;
        }

        public void setMaxPrice(BigDecimal maxPrice) {
            this.maxPrice = maxPrice;
        }
    }

    /**
     * Classe interne pour les statistiques des produits
     */
    public static class ProductStats {
        private long activeCount;
        private long availableCount;
        private long outOfStockCount;

        // Getters et Setters
        public long getActiveCount() {
            return activeCount;
        }

        public void setActiveCount(long activeCount) {
            this.activeCount = activeCount;
        }

        public long getAvailableCount() {
            return availableCount;
        }

        public void setAvailableCount(long availableCount) {
            this.availableCount = availableCount;
        }

        public long getOutOfStockCount() {
            return outOfStockCount;
        }

        public void setOutOfStockCount(long outOfStockCount) {
            this.outOfStockCount = outOfStockCount;
        }
    }
}