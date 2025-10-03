package arona.commerce.vente.bigueshop.repository;

import arona.commerce.vente.bigueshop.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Category
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    Optional<Category> findByName(String name);
    
    boolean existsByName(String name);
    
    List<Category> findByActiveTrue();
    
    List<Category> findByActiveFalse();
    
    List<Category> findByActiveTrueOrderByDisplayOrderAsc();
    
    @Query("SELECT c FROM Category c WHERE c.active = true AND " +
           "(LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Category> searchActiveCategories(@Param("keyword") String keyword);
    
    @Query("SELECT c FROM Category c WHERE c.active = true AND SIZE(c.products) > 0 ORDER BY c.displayOrder ASC")
    List<Category> findActiveCategoriesWithProducts();
    
    @Query("SELECT c FROM Category c LEFT JOIN c.products p WHERE c.active = true GROUP BY c ORDER BY COUNT(p) DESC")
    List<Category> findActiveCategoriesOrderByProductCount();
    
    @Query("SELECT COUNT(c) FROM Category c WHERE c.active = true")
    long countActiveCategories();
    
    // Méthodes pour les statistiques
    long countByActiveTrue();
    
    @Query("SELECT c.name, COUNT(p), c.active FROM Category c LEFT JOIN c.products p GROUP BY c.id, c.name, c.active")
    List<Object[]> countProductsByCategory();
}