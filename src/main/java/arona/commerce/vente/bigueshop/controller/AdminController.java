package arona.commerce.vente.bigueshop.controller;

import arona.commerce.vente.bigueshop.dto.ApiResponse;
import arona.commerce.vente.bigueshop.model.User;
import arona.commerce.vente.bigueshop.model.UserRole;
import arona.commerce.vente.bigueshop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrôleur pour l'administration
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administration", description = "API pour l'administration")
public class AdminController {

    @Autowired
    private UserService userService;

    // === GESTION DES UTILISATEURS ===

    @GetMapping("/users")
    @Operation(summary = "Liste des utilisateurs", description = "Récupère la liste paginée des utilisateurs")
    public ResponseEntity<ApiResponse> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<User> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(ApiResponse.success("Liste des utilisateurs", users));
    }

    @GetMapping("/users/{id}")
    @Operation(summary = "Détails utilisateur", description = "Récupère les détails d'un utilisateur")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("Détails de l'utilisateur", user));
    }

    @GetMapping("/users/role/{role}")
    @Operation(summary = "Utilisateurs par rôle", description = "Récupère les utilisateurs par rôle")
    public ResponseEntity<ApiResponse> getUsersByRole(
            @PathVariable UserRole role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<User> users = userService.getUsersByRole(role, pageable);
        return ResponseEntity.ok(ApiResponse.success("Utilisateurs " + role.getDisplayName(), users));
    }

    @GetMapping("/users/search")
    @Operation(summary = "Rechercher des utilisateurs", description = "Recherche des utilisateurs par nom ou email")
    public ResponseEntity<ApiResponse> searchUsers(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = userService.searchUsers(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", users));
    }

    @PutMapping("/users/{id}/role")
    @Operation(summary = "Changer le rôle", description = "Change le rôle d'un utilisateur")
    public ResponseEntity<ApiResponse> changeUserRole(@PathVariable Long id, @RequestParam UserRole role) {
        User user = userService.changeUserRole(id, role);
        return ResponseEntity.ok(ApiResponse.success("Rôle modifié avec succès", user));
    }

    @PutMapping("/users/{id}/activate")
    @Operation(summary = "Activer un utilisateur", description = "Active un compte utilisateur")
    public ResponseEntity<ApiResponse> activateUser(@PathVariable Long id) {
        User user = userService.activateUser(id);
        return ResponseEntity.ok(ApiResponse.success("Utilisateur activé", user));
    }

    @PutMapping("/users/{id}/deactivate")
    @Operation(summary = "Désactiver un utilisateur", description = "Désactive un compte utilisateur")
    public ResponseEntity<ApiResponse> deactivateUser(@PathVariable Long id) {
        User user = userService.deactivateUser(id);
        return ResponseEntity.ok(ApiResponse.success("Utilisateur désactivé", user));
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Supprimer un utilisateur", description = "Supprime définitivement un utilisateur")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("Utilisateur supprimé avec succès"));
    }

    // === STATISTIQUES GÉNÉRALES ===

    @GetMapping("/stats/dashboard")
    @Operation(summary = "Tableau de bord", description = "Récupère les statistiques du tableau de bord")
    public ResponseEntity<ApiResponse> getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        
        // Statistiques des utilisateurs
        stats.setTotalUsers(userService.getTotalUsersCount());
        stats.setActiveUsers(userService.getActiveUsersCount());
        stats.setNewUsersThisMonth(userService.getNewUsersThisMonth());
        
        return ResponseEntity.ok(ApiResponse.success("Statistiques du tableau de bord", stats));
    }

    @GetMapping("/stats/users")
    @Operation(summary = "Statistiques utilisateurs", description = "Récupère les statistiques détaillées des utilisateurs")
    public ResponseEntity<ApiResponse> getUserStats() {
        UserStats stats = new UserStats();
        
        stats.setTotalUsers(userService.getTotalUsersCount());
        stats.setActiveUsers(userService.getActiveUsersCount());
        stats.setInactiveUsers(userService.getInactiveUsersCount());
        stats.setClientCount(userService.countUsersByRole(UserRole.CLIENT));
        stats.setAdminCount(userService.countUsersByRole(UserRole.ADMIN));
        
        // Statistiques par période
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfMonth = startOfMonth.plusMonths(1).minusSeconds(1);
        stats.setNewUsersThisMonth(userService.getNewUsersByPeriod(startOfMonth, endOfMonth));
        
        LocalDateTime startOfWeek = LocalDateTime.now().minusDays(7);
        stats.setNewUsersThisWeek(userService.getNewUsersByPeriod(startOfWeek, LocalDateTime.now()));
        
        return ResponseEntity.ok(ApiResponse.success("Statistiques des utilisateurs", stats));
    }

    @GetMapping("/stats/users/monthly/{year}")
    @Operation(summary = "Inscriptions mensuelles", description = "Récupère les statistiques d'inscriptions mensuelles")
    public ResponseEntity<ApiResponse> getMonthlyUserStats(@PathVariable int year) {
        List<Object[]> registrationStats = userService.getMonthlyRegistrationStats(year);
        
        MonthlyUserStats stats = new MonthlyUserStats();
        stats.setYear(year);
        stats.setRegistrationStats(registrationStats);
        
        return ResponseEntity.ok(ApiResponse.success("Statistiques mensuelles des inscriptions", stats));
    }

    // === LOGS ET MONITORING ===

    @GetMapping("/logs/recent")
    @Operation(summary = "Logs récents", description = "Récupère les logs récents du système")
    public ResponseEntity<ApiResponse> getRecentLogs(
            @RequestParam(defaultValue = "100") int limit) {
        
        // Cette méthode pourrait être implémentée pour récupérer les logs
        // depuis une base de données ou un fichier de log
        
        return ResponseEntity.ok(ApiResponse.success("Logs récents", "Feature à implémenter"));
    }

    @GetMapping("/system/health")
    @Operation(summary = "État du système", description = "Vérifie l'état de santé du système")
    public ResponseEntity<ApiResponse> getSystemHealth() {
        SystemHealth health = new SystemHealth();
        
        // Vérifications basiques
        health.setDatabaseConnected(true); // À implémenter
        health.setMemoryUsage(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        health.setTotalMemory(Runtime.getRuntime().totalMemory());
        health.setFreeMemory(Runtime.getRuntime().freeMemory());
        health.setUptime(System.currentTimeMillis()); // À calculer correctement
        
        return ResponseEntity.ok(ApiResponse.success("État du système", health));
    }

    /**
     * Classe interne pour les statistiques du tableau de bord
     */
    public static class DashboardStats {
        private long totalUsers;
        private long activeUsers;
        private long newUsersThisMonth;

        // Getters et Setters
        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        
        public long getActiveUsers() { return activeUsers; }
        public void setActiveUsers(long activeUsers) { this.activeUsers = activeUsers; }
        
        public long getNewUsersThisMonth() { return newUsersThisMonth; }
        public void setNewUsersThisMonth(long newUsersThisMonth) { this.newUsersThisMonth = newUsersThisMonth; }
    }

    /**
     * Classe interne pour les statistiques détaillées des utilisateurs
     */
    public static class UserStats {
        private long totalUsers;
        private long activeUsers;
        private long inactiveUsers;
        private long clientCount;
        private long adminCount;
        private long newUsersThisMonth;
        private long newUsersThisWeek;

        // Getters et Setters
        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        
        public long getActiveUsers() { return activeUsers; }
        public void setActiveUsers(long activeUsers) { this.activeUsers = activeUsers; }
        
        public long getInactiveUsers() { return inactiveUsers; }
        public void setInactiveUsers(long inactiveUsers) { this.inactiveUsers = inactiveUsers; }
        
        public long getClientCount() { return clientCount; }
        public void setClientCount(long clientCount) { this.clientCount = clientCount; }
        
        public long getAdminCount() { return adminCount; }
        public void setAdminCount(long adminCount) { this.adminCount = adminCount; }
        
        public long getNewUsersThisMonth() { return newUsersThisMonth; }
        public void setNewUsersThisMonth(long newUsersThisMonth) { this.newUsersThisMonth = newUsersThisMonth; }
        
        public long getNewUsersThisWeek() { return newUsersThisWeek; }
        public void setNewUsersThisWeek(long newUsersThisWeek) { this.newUsersThisWeek = newUsersThisWeek; }
    }

    /**
     * Classe interne pour les statistiques mensuelles des utilisateurs
     */
    public static class MonthlyUserStats {
        private int year;
        private List<Object[]> registrationStats;

        // Getters et Setters
        public int getYear() { return year; }
        public void setYear(int year) { this.year = year; }
        
        public List<Object[]> getRegistrationStats() { return registrationStats; }
        public void setRegistrationStats(List<Object[]> registrationStats) { this.registrationStats = registrationStats; }
    }

    /**
     * Classe interne pour la santé du système
     */
    public static class SystemHealth {
        private boolean databaseConnected;
        private long memoryUsage;
        private long totalMemory;
        private long freeMemory;
        private long uptime;

        // Getters et Setters
        public boolean isDatabaseConnected() { return databaseConnected; }
        public void setDatabaseConnected(boolean databaseConnected) { this.databaseConnected = databaseConnected; }
        
        public long getMemoryUsage() { return memoryUsage; }
        public void setMemoryUsage(long memoryUsage) { this.memoryUsage = memoryUsage; }
        
        public long getTotalMemory() { return totalMemory; }
        public void setTotalMemory(long totalMemory) { this.totalMemory = totalMemory; }
        
        public long getFreeMemory() { return freeMemory; }
        public void setFreeMemory(long freeMemory) { this.freeMemory = freeMemory; }
        
        public long getUptime() { return uptime; }
        public void setUptime(long uptime) { this.uptime = uptime; }
    }
}