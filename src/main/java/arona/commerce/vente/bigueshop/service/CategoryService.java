package arona.commerce.vente.bigueshop.service;

import arona.commerce.vente.bigueshop.exception.ResourceNotFoundException;
import arona.commerce.vente.bigueshop.model.Category;
import arona.commerce.vente.bigueshop.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des catégories
 */
@Service
@Transactional
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Obtenir toutes les catégories
     */
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Obtenir toutes les catégories actives
     */
    public List<Category> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByDisplayOrderAsc();
    }

    /**
     * Obtenir toutes les catégories inactives
     */
    public List<Category> getInactiveCategories() {
        return categoryRepository.findByActiveFalse();
    }

    /**
     * Obtenir une catégorie par ID
     */
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    /**
     * Obtenir une catégorie par nom
     */
    public Category getCategoryByName(String name) {
        return categoryRepository.findByName(name)
            .orElseThrow(() -> new ResourceNotFoundException("Category", "name", name));
    }

    /**
     * Rechercher des catégories actives
     */
    public List<Category> searchActiveCategories(String keyword) {
        return categoryRepository.searchActiveCategories(keyword);
    }

    /**
     * Obtenir les catégories actives avec des produits
     */
    public List<Category> getActiveCategoriesWithProducts() {
        return categoryRepository.findActiveCategoriesWithProducts();
    }

    /**
     * Obtenir les catégories actives triées par nombre de produits
     */
    public List<Category> getCategoriesOrderByProductCount() {
        return categoryRepository.findActiveCategoriesOrderByProductCount();
    }

    /**
     * Créer une nouvelle catégorie
     */
    public Category createCategory(Category category) {
        // Vérifier si le nom existe déjà
        if (categoryRepository.existsByName(category.getName())) {
            throw new IllegalArgumentException("Une catégorie avec ce nom existe déjà");
        }
        
        return categoryRepository.save(category);
    }

    /**
     * Mettre à jour une catégorie
     */
    public Category updateCategory(Long id, Category categoryDetails) {
        Category category = getCategoryById(id);
        
        // Vérifier si le nouveau nom existe déjà (sauf pour cette catégorie)
        if (!category.getName().equals(categoryDetails.getName()) && 
            categoryRepository.existsByName(categoryDetails.getName())) {
            throw new IllegalArgumentException("Une catégorie avec ce nom existe déjà");
        }
        
        category.setName(categoryDetails.getName());
        category.setDescription(categoryDetails.getDescription());
        category.setDisplayOrder(categoryDetails.getDisplayOrder());
        return categoryRepository.save(category);
    }

    /**
     * Activer une catégorie
     */
    public Category activateCategory(Long id) {
        Category category = getCategoryById(id);
        category.setActive(true);
        return categoryRepository.save(category);
    }

    /**
     * Désactiver une catégorie
     */
    public Category deactivateCategory(Long id) {
        Category category = getCategoryById(id);
        category.setActive(false);
        return categoryRepository.save(category);
    }

    /**
     * Mettre à jour l'ordre d'affichage d'une catégorie
     */
    public Category updateDisplayOrder(Long id, int displayOrder) {
        Category category = getCategoryById(id);
        category.setDisplayOrder(displayOrder);
        return categoryRepository.save(category);
    }

    /**
     * Supprimer une catégorie
     */
    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);
        
        // Vérifier si la catégorie a des produits
        if (category.getActiveProductCount() > 0) {
            throw new IllegalStateException("Impossible de supprimer une catégorie qui contient des produits actifs");
        }
        
        categoryRepository.delete(category);
    }

    /**
     * Vérifier si un nom de catégorie existe
     */
    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }

    /**
     * Compter les catégories actives
     */
    public long countActiveCategories() {
        return categoryRepository.countActiveCategories();
    }

    /**
     * Vérifier l'existence d'une catégorie
     */
    public boolean existsById(Long id) {
        return categoryRepository.existsById(id);
    }

    /**
     * Obtenir une catégorie en option
     */
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    /**
     * Obtenir une catégorie par nom en option
     */
    public Optional<Category> findByName(String name) {
        return categoryRepository.findByName(name);
    }
}