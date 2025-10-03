package arona.commerce.vente.bigueshop.repository;

import arona.commerce.vente.bigueshop.model.User;
import arona.commerce.vente.bigueshop.model.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité User
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUsernameOrEmail(String username, String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    List<User> findByRole(UserRole role);
    
    List<User> findByActiveTrue();
    
    List<User> findByActiveFalse();
    
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.active = true")
    List<User> findActiveUsersByRole(@Param("role") UserRole role);
    
    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<User> searchUsers(@Param("keyword") String keyword);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") UserRole role);
    
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.active = true ORDER BY u.createdAt DESC")
    List<User> findRecentActiveUsersByRole(@Param("role") UserRole role);

    /**
     * Trouve les utilisateurs par rôle avec pagination
     */
    Page<User> findByRole(UserRole role, Pageable pageable);

    /**
     * Recherche des utilisateurs par nom, prénom ou email avec pagination
     */
    Page<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String firstName, String lastName, String email, Pageable pageable);

    /**
     * Compte les utilisateurs actifs
     */
    long countByActiveTrue();

    /**
     * Compte les utilisateurs inactifs
     */
    long countByActiveFalse();

    /**
     * Compte les utilisateurs créés entre deux dates
     */
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Statistiques d'inscription mensuelles
     */
    @Query("SELECT MONTH(u.createdAt) as month, COUNT(u) as count " +
           "FROM User u WHERE YEAR(u.createdAt) = :year " +
           "GROUP BY MONTH(u.createdAt) ORDER BY MONTH(u.createdAt)")
    List<Object[]> getMonthlyRegistrationStats(@Param("year") int year);
}