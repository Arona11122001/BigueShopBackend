package arona.commerce.vente.bigueshop.config;

import arona.commerce.vente.bigueshop.dto.RegisterRequest;
import arona.commerce.vente.bigueshop.model.User;
import arona.commerce.vente.bigueshop.model.UserRole;
import arona.commerce.vente.bigueshop.service.AuthService;
import arona.commerce.vente.bigueshop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuration pour créer un utilisateur administrateur par défaut
 */
@Configuration
public class AdminUserConfig {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Créer un utilisateur administrateur par défaut au démarrage de l'application
     */
    @Bean
    CommandLineRunner initAdminUser() {
        return args -> {
            // Vérifier si un admin existe déjà
            if (userRepository.findActiveUsersByRole(UserRole.ADMIN).isEmpty()) {
                System.out.println("Aucun administrateur trouvé. Création d'un admin par défaut...");
                
                // Créer l'utilisateur admin par défaut
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@bigueshop.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setFirstName("Admin");
                admin.setLastName("BiguéShop");
                admin.setPhoneNumber("+221 77 000 00 00");
                admin.setAddress("123 Rue de l'Administration");
                admin.setCity("Dakar");
                admin.setPostalCode("10000");
                admin.setCountry("Sénégal");
                admin.setRole(UserRole.ADMIN);
                admin.setActive(true);
                
                userRepository.save(admin);
                
                System.out.println("Administrateur créé avec les identifiants:");
                System.out.println("Email: admin@bigueshop.com");
                System.out.println("Mot de passe: admin123");
                System.out.println("Nom d'utilisateur: admin");
            } else {
                System.out.println("Un administrateur existe déjà dans la base de données.");
            }
        };
    }
}