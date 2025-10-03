package arona.commerce.vente.bigueshop.controller;

import arona.commerce.vente.bigueshop.dto.ApiResponse;
import arona.commerce.vente.bigueshop.dto.CategoryDTO;
import arona.commerce.vente.bigueshop.model.Category;
import arona.commerce.vente.bigueshop.service.CategoryService;
import arona.commerce.vente.bigueshop.util.DTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur pour la gestion des catégories
 */
@RestController
@RequestMapping("/api/categories")
@Tag(name = "Catégories", description = "API pour la gestion des catégories de produits")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    @Operation(summary = "Obtenir toutes les catégories", description = "Récupère la liste de toutes les catégories actives")
    public ResponseEntity<ApiResponse> getAllActiveCategories() {
        List<Category> categories = categoryService.getActiveCategories();
        List<CategoryDTO> categoryDTOs = categories.stream()
            .map(DTOMapper::toCategoryDTO)
            .toList();
        return ResponseEntity.ok(ApiResponse.success("Liste des catégories", categoryDTOs));
    }

    @GetMapping("/all")
    // @PreAuthorize("hasRole('ADMIN')") // Temporairement désactivé pour diagnostic
    @Operation(summary = "Obtenir toutes les catégories (Admin)", description = "Récupère la liste de toutes les catégories (actives et inactives)")
    public ResponseEntity<ApiResponse> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        List<CategoryDTO> categoryDTOs = categories.stream()
            .map(DTOMapper::toCategoryDTO)
            .toList();
        return ResponseEntity.ok(ApiResponse.success("Liste complète des catégories", categoryDTOs));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une catégorie", description = "Récupère une catégorie par son ID")
    public ResponseEntity<ApiResponse> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        CategoryDTO categoryDTO = DTOMapper.toCategoryDTO(category);
        return ResponseEntity.ok(ApiResponse.success("Détails de la catégorie", categoryDTO));
    }

    @GetMapping("/search")
    @Operation(summary = "Rechercher des catégories", description = "Recherche des catégories par mot-clé")
    public ResponseEntity<ApiResponse> searchCategories(@RequestParam String keyword) {
        List<Category> categories = categoryService.searchActiveCategories(keyword);
        return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", categories));
    }

    @GetMapping("/with-products")
    @Operation(summary = "Catégories avec produits", description = "Récupère les catégories qui contiennent des produits")
    public ResponseEntity<ApiResponse> getCategoriesWithProducts() {
        List<Category> categories = categoryService.getActiveCategoriesWithProducts();
        return ResponseEntity.ok(ApiResponse.success("Catégories avec produits", categories));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer une catégorie", description = "Crée une nouvelle catégorie")
    public ResponseEntity<ApiResponse> createCategory(@Valid @RequestBody Category category) {
        Category createdCategory = categoryService.createCategory(category);
        return ResponseEntity.ok(ApiResponse.success("Catégorie créée avec succès", createdCategory));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier une catégorie", description = "Modifie une catégorie existante")
    public ResponseEntity<ApiResponse> updateCategory(@PathVariable Long id, @Valid @RequestBody Category categoryDetails) {
        Category updatedCategory = categoryService.updateCategory(id, categoryDetails);
        return ResponseEntity.ok(ApiResponse.success("Catégorie modifiée avec succès", updatedCategory));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activer une catégorie", description = "Active une catégorie")
    public ResponseEntity<ApiResponse> activateCategory(@PathVariable Long id) {
        Category category = categoryService.activateCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Catégorie activée", category));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Désactiver une catégorie", description = "Désactive une catégorie")
    public ResponseEntity<ApiResponse> deactivateCategory(@PathVariable Long id) {
        Category category = categoryService.deactivateCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Catégorie désactivée", category));
    }

    @PutMapping("/{id}/display-order")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier l'ordre d'affichage", description = "Modifie l'ordre d'affichage d'une catégorie")
    public ResponseEntity<ApiResponse> updateDisplayOrder(@PathVariable Long id, @RequestParam int displayOrder) {
        Category category = categoryService.updateDisplayOrder(id, displayOrder);
        return ResponseEntity.ok(ApiResponse.success("Ordre d'affichage modifié", category));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une catégorie", description = "Supprime une catégorie")
    public ResponseEntity<ApiResponse> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Catégorie supprimée avec succès"));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Statistiques des catégories", description = "Récupère les statistiques des catégories")
    public ResponseEntity<ApiResponse> getCategoryStats() {
        long activeCount = categoryService.countActiveCategories();
        List<Category> categoriesWithProducts = categoryService.getActiveCategoriesWithProducts();
        
        CategoryStats stats = new CategoryStats();
        stats.setActiveCount(activeCount);
        stats.setCategoriesWithProducts(categoriesWithProducts.size());
        
        return ResponseEntity.ok(ApiResponse.success("Statistiques des catégories", stats));
    }

    /**
     * Classe interne pour les statistiques des catégories
     */
    public static class CategoryStats {
        private long activeCount;
        private int categoriesWithProducts;

        // Getters et Setters
        public long getActiveCount() {
            return activeCount;
        }

        public void setActiveCount(long activeCount) {
            this.activeCount = activeCount;
        }

        public int getCategoriesWithProducts() {
            return categoriesWithProducts;
        }

        public void setCategoriesWithProducts(int categoriesWithProducts) {
            this.categoriesWithProducts = categoriesWithProducts;
        }
    }
}