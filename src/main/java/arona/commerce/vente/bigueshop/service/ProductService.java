package arona.commerce.vente.bigueshop.service;

import arona.commerce.vente.bigueshop.dto.CreateProductRequest;
import arona.commerce.vente.bigueshop.dto.UpdateProductRequest;
import arona.commerce.vente.bigueshop.exception.ResourceNotFoundException;
import arona.commerce.vente.bigueshop.model.*;
import arona.commerce.vente.bigueshop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des produits
 */
@Service
@Transactional
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CategoryService categoryService;

    /**
     * Obtenir tous les produits
     */
    public List<Product> getAllProducts() {
        return productRepository.findAllWithCategories();
    }

    /**
     * Obtenir tous les produits avec pagination
     */
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    /**
     * Obtenir tous les produits actifs avec pagination
     */
    public Page<Product> getActiveProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable);
    }

    /**
     * Obtenir un produit par ID
     */
    public Product getProductById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }

    /**
     * Obtenir les produits par catégorie
     */
    public List<Product> getProductsByCategory(Long categoryId) {
        Category category = categoryService.getCategoryById(categoryId);
        return productRepository.findByCategoryAndActiveTrue(category);
    }

    /**
     * Obtenir les produits par catégorie avec pagination
     */
    public Page<Product> getProductsByCategory(Long categoryId, Pageable pageable) {
        Category category = categoryService.getCategoryById(categoryId);
        return productRepository.findByCategoryAndActiveTrue(category, pageable);
    }

    /**
     * Obtenir les produits en vedette
     */
    public List<Product> getFeaturedProducts() {
        return productRepository.findByFeaturedTrueAndActiveTrue();
    }

    /**
     * Obtenir les produits disponibles
     */
    public List<Product> getAvailableProducts() {
        return productRepository.findAvailableProducts();
    }

    /**
     * Obtenir les produits en rupture de stock
     */
    public List<Product> getOutOfStockProducts() {
        return productRepository.findOutOfStockProducts();
    }

    /**
     * Obtenir les produits avec stock faible
     */
    public List<Product> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold);
    }

    /**
     * Rechercher des produits actifs
     */
    public Page<Product> searchActiveProducts(String keyword, Pageable pageable) {
        return productRepository.searchActiveProducts(keyword, pageable);
    }

    /**
     * Filtrer les produits par prix
     */
    public Page<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository.findByPriceRange(minPrice, maxPrice, pageable);
    }

    /**
     * Filtrer les produits avec tous les critères
     */
    public Page<Product> getProductsWithFilters(Long categoryId, BigDecimal minPrice, BigDecimal maxPrice,
                                                String size, String color, String keyword, Pageable pageable) {
        Category category = categoryId != null ? categoryService.getCategoryById(categoryId) : null;
        return productRepository.findWithFilters(category, minPrice, maxPrice, size, color, keyword, pageable);
    }

    /**
     * Obtenir les produits par taille
     */
    public List<Product> getProductsBySize(String size) {
        return productRepository.findBySizeAndActiveTrue(size);
    }

    /**
     * Obtenir les produits par couleur
     */
   

    /**
     * Obtenir les produits par taille et couleur
     */
    public List<Product> getProductsBySizeAndColor(String size, String color) {
        return productRepository.findBySizeAndColorAndActiveTrue(size, color);
    }

    /**
     * Obtenir les produits récents
     */
    public List<Product> getRecentProducts(Pageable pageable) {
        return productRepository.findRecentProducts(pageable);
    }

    /**
     * Obtenir les produits les plus vendus
     */
    public List<Product> getBestSellerProducts(Pageable pageable) {
        return productRepository.findBestSellerProducts(pageable);
    }

    /**
     * Obtenir les prix min et max
     */
    public BigDecimal getMinPrice() {
        return productRepository.findMinPrice();
    }

    public BigDecimal getMaxPrice() {
        return productRepository.findMaxPrice();
    }

    /**
     * Créer un nouveau produit
     */
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    /**
     * Créer un nouveau produit à partir du DTO
     */
    public Product createProduct(CreateProductRequest request) {
        // Récupérer la catégorie
        Category category = categoryService.getCategoryById(request.getCategoryId());
        
        // Créer le produit
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(category);
        product.setImageUrl(request.getImageUrl());
        product.setSize(request.getSize());
        product.setColor(request.getColor());
        product.setMaterial(request.getMaterial());
        product.setFeatured(request.getFeatured() != null ? request.getFeatured() : false);
        product.setActive(request.getActive() != null ? request.getActive() : true);
        
        return productRepository.save(product);
    }

    /**
     * Mettre à jour un produit avec DTO
     */
    public Product updateProduct(Long id, UpdateProductRequest request) {
        Product product = getProductById(id);
        Category category = categoryService.getCategoryById(request.getCategoryId());
        
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(category);
        product.setFeatured(request.getFeatured());
        product.setImageUrl(request.getImageUrl());
        product.setSize(request.getSize());
        product.setColor(request.getColor());
        product.setMaterial(request.getMaterial());
        product.setActive(request.getActive());
        
        return productRepository.save(product);
    }

    /**
     * Mettre à jour un produit (ancienne méthode, gardée pour compatibilité)
     */
    public Product updateProduct(Long id, Product productDetails) {
        Product product = getProductById(id);
        
        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setStock(productDetails.getStock());
        product.setCategory(productDetails.getCategory());
        product.setFeatured(productDetails.getFeatured());
        product.setImageUrl(productDetails.getImageUrl());
        product.setSize(productDetails.getSize());
        product.setColor(productDetails.getColor());
        product.setMaterial(productDetails.getMaterial());
        product.setActive(productDetails.getActive());
        
        return productRepository.save(product);
    }

    /**
     * Activer un produit
     */
    public Product activateProduct(Long id) {
        Product product = getProductById(id);
        product.setActive(true);
        return productRepository.save(product);
    }

    /**
     * Désactiver un produit
     */
    public Product deactivateProduct(Long id) {
        Product product = getProductById(id);
        product.setActive(false);
        return productRepository.save(product);
    }

    /**
     * Mettre à jour le stock d'un produit
     */
    public Product updateStock(Long id, int newStock) {
        Product product = getProductById(id);
        product.setStock(newStock);
        return productRepository.save(product);
    }

    /**
     * Diminuer le stock d'un produit
     */
    public Product decreaseStock(Long id, int quantity) {
        Product product = getProductById(id);
        if (product.getStock() < quantity) {
            throw new IllegalStateException("Stock insuffisant");
        }
        product.decreaseStock(quantity);
        return productRepository.save(product);
    }

    /**
     * Augmenter le stock d'un produit
     */
    public Product increaseStock(Long id, int quantity) {
        Product product = getProductById(id);
        product.increaseStock(quantity);
        return productRepository.save(product);
    }

    /**
     * Mettre un produit en vedette
     */
    public Product setFeatured(Long id, boolean featured) {
        Product product = getProductById(id);
        product.setFeatured(featured);
        return productRepository.save(product);
    }

    /**
     * Supprimer un produit
     */
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    /**
     * Compter les produits actifs
     */
    public long countActiveProducts() {
        return productRepository.countActiveProducts();
    }

    /**
     * Compter les produits disponibles
     */
    public long countAvailableProducts() {
        return productRepository.countAvailableProducts();
    }

    /**
     * Vérifier l'existence d'un produit
     */
    public boolean existsById(Long id) {
        return productRepository.existsById(id);
    }

    /**
     * Obtenir un produit en option
     */
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    /**
     * Obtenir la distribution des produits par catégorie
     */
    public List<Object[]> getProductCountByCategory() {
        return productRepository.countProductsByCategory();
    }

}