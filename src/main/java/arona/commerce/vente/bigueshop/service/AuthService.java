package arona.commerce.vente.bigueshop.service;

import arona.commerce.vente.bigueshop.dto.LoginRequest;
import arona.commerce.vente.bigueshop.dto.RegisterRequest;
import arona.commerce.vente.bigueshop.dto.JwtResponse;
import arona.commerce.vente.bigueshop.exception.BusinessException;
import arona.commerce.vente.bigueshop.model.User;
import arona.commerce.vente.bigueshop.model.UserRole;
import arona.commerce.vente.bigueshop.repository.UserRepository;
import arona.commerce.vente.bigueshop.util.JwtUtils;
import arona.commerce.vente.bigueshop.util.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service d'authentification
 */
@Service
@Transactional
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private CartService cartService;

    /**
     * Authentification d'un utilisateur
     */
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.getUsernameOrEmail(),
                loginRequest.getPassword()
            )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        return new JwtResponse(
            jwt,
            userPrincipal.getId(),
            userPrincipal.getUsername(),
            userPrincipal.getEmail(),
            userPrincipal.getFirstName(),
            userPrincipal.getLastName(),
            userPrincipal.getAuthorities().iterator().next().getAuthority().equals("ROLE_ADMIN") ? 
                UserRole.ADMIN : UserRole.CLIENT
        );
    }

    /**
     * Enregistrement d'un nouvel utilisateur
     */
    public User registerUser(RegisterRequest registerRequest) {
        // Vérifier si le nom d'utilisateur existe déjà
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BusinessException("Ce nom d'utilisateur est déjà utilisé !");
        }

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BusinessException("Cette adresse email est déjà utilisée !");
        }

        // Créer le nouvel utilisateur
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setPhoneNumber(registerRequest.getPhone() != null ? registerRequest.getPhone() : registerRequest.getPhoneNumber());
        user.setAddress(registerRequest.getAddress());
        user.setCity(registerRequest.getCity());
        user.setPostalCode(registerRequest.getPostalCode());
        user.setCountry(registerRequest.getCountry());
        
        // Assigner le rôle demandé ou CLIENT par défaut
        if (registerRequest.getRole() != null) {
            try {
                user.setRole(UserRole.valueOf(registerRequest.getRole().toUpperCase()));
            } catch (IllegalArgumentException e) {
                user.setRole(UserRole.CLIENT);
            }
        } else {
            user.setRole(UserRole.CLIENT);
        }
        user.setActive(true);

        User savedUser = userRepository.save(user);
        
        // Créer un panier pour le nouvel utilisateur
        cartService.createCartForUser(savedUser);
        
        return savedUser;
    }

    /**
     * Enregistrement d'un administrateur
     */
    public User registerAdmin(RegisterRequest registerRequest) {
        // Vérifier si le nom d'utilisateur existe déjà
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BusinessException("Ce nom d'utilisateur est déjà utilisé !");
        }

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BusinessException("Cette adresse email est déjà utilisée !");
        }

        // Créer le nouvel administrateur
        User admin = new User();
        admin.setUsername(registerRequest.getUsername());
        admin.setEmail(registerRequest.getEmail());
        admin.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        admin.setFirstName(registerRequest.getFirstName());
        admin.setLastName(registerRequest.getLastName());
        admin.setPhoneNumber(registerRequest.getPhoneNumber());
        admin.setAddress(registerRequest.getAddress());
        admin.setCity(registerRequest.getCity());
        admin.setPostalCode(registerRequest.getPostalCode());
        admin.setCountry(registerRequest.getCountry());
        admin.setRole(UserRole.ADMIN);
        admin.setActive(true);

        return userRepository.save(admin);
    }

    /**
     * Vérification de la disponibilité du nom d'utilisateur
     */
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    /**
     * Vérification de la disponibilité de l'email
     */
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    /**
     * Obtenir l'utilisateur actuellement connecté
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        
        // Vérifier si le principal est bien un UserPrincipal
        if (principal instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) principal;
            return userRepository.findById(userPrincipal.getId()).orElse(null);
        }
        
        // Si c'est un String (utilisateur anonyme) ou autre type
        return null;
    }

    /**
     * Obtenir l'ID de l'utilisateur actuellement connecté
     */
    public Long getCurrentUserId() {
        User currentUser = getCurrentUser();
        return currentUser != null ? currentUser.getId() : null;
    }

    /**
     * Vérifier si l'utilisateur actuel est administrateur
     */
    public boolean isCurrentUserAdmin() {
        User currentUser = getCurrentUser();
        return currentUser != null && currentUser.getRole() == UserRole.ADMIN;
    }
}