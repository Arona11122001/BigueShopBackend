package arona.commerce.vente.bigueshop.service;

import arona.commerce.vente.bigueshop.exception.ResourceNotFoundException;
import arona.commerce.vente.bigueshop.model.User;
import arona.commerce.vente.bigueshop.model.UserRole;
import arona.commerce.vente.bigueshop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des utilisateurs
 */
@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Obtenir tous les utilisateurs
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Obtenir tous les utilisateurs avec pagination
     */
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * Obtenir un utilisateur par ID
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    /**
     * Obtenir un utilisateur par nom d'utilisateur
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    /**
     * Obtenir un utilisateur par email
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    /**
     * Rechercher des utilisateurs
     */
    public List<User> searchUsers(String keyword) {
        return userRepository.searchUsers(keyword);
    }

    /**
     * Obtenir les utilisateurs par rôle
     */
    public List<User> getUsersByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    /**
     * Obtenir les utilisateurs actifs
     */
    public List<User> getActiveUsers() {
        return userRepository.findByActiveTrue();
    }

    /**
     * Obtenir les utilisateurs inactifs
     */
    public List<User> getInactiveUsers() {
        return userRepository.findByActiveFalse();
    }

    /**
     * Obtenir les clients actifs
     */
    public List<User> getActiveClients() {
        return userRepository.findActiveUsersByRole(UserRole.CLIENT);
    }

    /**
     * Obtenir les administrateurs actifs
     */
    public List<User> getActiveAdmins() {
        return userRepository.findActiveUsersByRole(UserRole.ADMIN);
    }

    /**
     * Mettre à jour un utilisateur
     */
    public User updateUser(Long id, User userDetails) {
        User user = getUserById(id);
        
        user.setFirstName(userDetails.getFirstName());
        user.setLastName(userDetails.getLastName());
        user.setEmail(userDetails.getEmail());
        user.setPhoneNumber(userDetails.getPhoneNumber());
        user.setAddress(userDetails.getAddress());
        user.setCity(userDetails.getCity());
        user.setPostalCode(userDetails.getPostalCode());
        user.setCountry(userDetails.getCountry());
        
        return userRepository.save(user);
    }

    /**
     * Mettre à jour le profil d'un utilisateur (informations de base)
     */
    public User updateUserProfile(Long id, User userDetails) {
        User user = getUserById(id);
        
        user.setFirstName(userDetails.getFirstName());
        user.setLastName(userDetails.getLastName());
        user.setPhoneNumber(userDetails.getPhoneNumber());
        user.setAddress(userDetails.getAddress());
        user.setCity(userDetails.getCity());
        user.setPostalCode(userDetails.getPostalCode());
        user.setCountry(userDetails.getCountry());
        
        return userRepository.save(user);
    }

    /**
     * Changer le mot de passe d'un utilisateur
     */
    public void changePassword(Long id, String currentPassword, String newPassword) {
        User user = getUserById(id);
        
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Mot de passe actuel incorrect");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Activer un utilisateur
     */
    public User activateUser(Long id) {
        User user = getUserById(id);
        user.setActive(true);
        return userRepository.save(user);
    }

    /**
     * Désactiver un utilisateur
     */
    public User deactivateUser(Long id) {
        User user = getUserById(id);
        user.setActive(false);
        return userRepository.save(user);
    }

    /**
     * Changer le rôle d'un utilisateur
     */
    public User changeUserRole(Long id, UserRole newRole) {
        User user = getUserById(id);
        user.setRole(newRole);
        return userRepository.save(user);
    }

    /**
     * Supprimer un utilisateur
     */
    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    /**
     * Vérifier si un nom d'utilisateur existe
     */
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Vérifier si un email existe
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Compter les utilisateurs par rôle
     */
    public long countUsersByRole(UserRole role) {
        return userRepository.countByRole(role);
    }

    /**
     * Obtenir les utilisateurs récents par rôle
     */
    public List<User> getRecentUsersByRole(UserRole role) {
        return userRepository.findRecentActiveUsersByRole(role);
    }

    /**
     * Vérifier l'existence d'un utilisateur
     */
    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }

    /**
     * Obtenir un utilisateur en option
     */
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Récupère les utilisateurs par rôle avec pagination
     */
    public Page<User> getUsersByRole(UserRole role, Pageable pageable) {
        return userRepository.findByRole(role, pageable);
    }

    /**
     * Recherche des utilisateurs avec pagination
     */
    public Page<User> searchUsers(String keyword, Pageable pageable) {
        return userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                keyword, keyword, keyword, pageable);
    }

    /**
     * Compte le nombre total d'utilisateurs
     */
    public long getTotalUsersCount() {
        return userRepository.count();
    }

    /**
     * Compte le nombre d'utilisateurs actifs
     */
    public long getActiveUsersCount() {
        return userRepository.countByActiveTrue();
    }

    /**
     * Compte le nombre d'utilisateurs inactifs
     */
    public long getInactiveUsersCount() {
        return userRepository.countByActiveFalse();
    }

    /**
     * Récupère le nombre de nouveaux utilisateurs ce mois
     */
    public long getNewUsersThisMonth() {
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfMonth = startOfMonth.plusMonths(1).minusSeconds(1);
        return userRepository.countByCreatedAtBetween(startOfMonth, endOfMonth);
    }

    /**
     * Récupère le nombre de nouveaux utilisateurs sur une période
     */
    public long getNewUsersByPeriod(LocalDateTime start, LocalDateTime end) {
        return userRepository.countByCreatedAtBetween(start, end);
    }

    /**
     * Récupère les statistiques d'inscription mensuelles pour une année
     */
    public List<Object[]> getMonthlyRegistrationStats(int year) {
        return userRepository.getMonthlyRegistrationStats(year);
    }

    /**
     * Obtient ou crée un utilisateur anonyme par défaut pour les commandes sans authentification
     */
    public User getOrCreateAnonymousUser() {
        Optional<User> anonymousUser = userRepository.findByEmail("anonymous@bigueshop.com");
        
        if (anonymousUser.isPresent()) {
            return anonymousUser.get();
        }
        
        // Créer un utilisateur anonyme par défaut
        User newAnonymousUser = new User();
        newAnonymousUser.setUsername("anonymous");
        newAnonymousUser.setEmail("anonymous@bigueshop.com");
        newAnonymousUser.setFirstName("Client");
        newAnonymousUser.setLastName("Anonyme");
        newAnonymousUser.setPassword(passwordEncoder.encode("anonymous123")); // Mot de passe temporaire
        newAnonymousUser.setRole(UserRole.CLIENT);
        newAnonymousUser.setActive(true);
        newAnonymousUser.setPhoneNumber("000000000");
        newAnonymousUser.setAddress("Adresse inconnue");
        newAnonymousUser.setCity("Ville inconnue");
        newAnonymousUser.setCountry("Pays inconnu");
        
        return userRepository.save(newAnonymousUser);
    }
}