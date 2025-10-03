package arona.commerce.vente.bigueshop.controller;

import arona.commerce.vente.bigueshop.dto.*;
import arona.commerce.vente.bigueshop.model.User;
import arona.commerce.vente.bigueshop.service.AuthService;
import arona.commerce.vente.bigueshop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur pour l'authentification
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "API pour l'authentification et l'enregistrement des utilisateurs")
public class AuthController {

    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserService userService;

    @PostMapping("/login")
    @Operation(summary = "Connexion utilisateur", description = "Authentifie un utilisateur et retourne un token JWT")
    public ResponseEntity<ApiResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(ApiResponse.success("Connexion réussie", jwtResponse));
    }

    @PostMapping("/register")
    @Operation(summary = "Enregistrement client", description = "Enregistre un nouveau client")
    public ResponseEntity<ApiResponse> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        User user = authService.registerUser(registerRequest);
        
        UserResponse userResponse = convertToUserResponse(user);
        return ResponseEntity.ok(ApiResponse.success("Compte créé avec succès", userResponse));
    }

    @PostMapping("/register-admin")
    @Operation(summary = "Enregistrement administrateur", description = "Enregistre un nouveau administrateur")
    public ResponseEntity<ApiResponse> registerAdmin(@Valid @RequestBody RegisterRequest registerRequest) {
        User admin = authService.registerAdmin(registerRequest);
        
        UserResponse userResponse = convertToUserResponse(admin);
        return ResponseEntity.ok(ApiResponse.success("Compte administrateur créé avec succès", userResponse));
    }

    @GetMapping("/check-username")
    @Operation(summary = "Vérifier nom d'utilisateur", description = "Vérifie si un nom d'utilisateur est disponible")
    public ResponseEntity<ApiResponse> checkUsernameAvailability(@RequestParam String username) {
        boolean isAvailable = authService.isUsernameAvailable(username);
        String message = isAvailable ? "Nom d'utilisateur disponible" : "Nom d'utilisateur déjà utilisé";
        return ResponseEntity.ok(ApiResponse.success(message, isAvailable));
    }

    @GetMapping("/check-email")
    @Operation(summary = "Vérifier email", description = "Vérifie si un email est disponible")
    public ResponseEntity<ApiResponse> checkEmailAvailability(@RequestParam String email) {
        boolean isAvailable = authService.isEmailAvailable(email);
        String message = isAvailable ? "Email disponible" : "Email déjà utilisé";
        return ResponseEntity.ok(ApiResponse.success(message, isAvailable));
    }

    @GetMapping("/me")
    @Operation(summary = "Profil utilisateur", description = "Récupère le profil de l'utilisateur connecté")
    public ResponseEntity<ApiResponse> getCurrentUser() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.ok(ApiResponse.error("Utilisateur non connecté"));
        }
        
        UserResponse userResponse = convertToUserResponse(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Profil utilisateur", userResponse));
    }

    @PutMapping("/change-password")
    @Operation(summary = "Changer le mot de passe", description = "Change le mot de passe de l'utilisateur connecté")
    public ResponseEntity<ApiResponse> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Utilisateur non connecté"));
        }

        // Vérifier que les nouveaux mots de passe correspondent
        if (!request.passwordsMatch()) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Les nouveaux mots de passe ne correspondent pas"));
        }

        try {
            userService.changePassword(currentUser.getId(), request.getCurrentPassword(), request.getNewPassword());
            return ResponseEntity.ok(ApiResponse.success("Mot de passe modifié avec succès", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(ApiResponse.error("Erreur lors du changement de mot de passe"));
        }
    }

    /**
     * Convertit une entité User en UserResponse
     */
    private UserResponse convertToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setAddress(user.getAddress());
        response.setCity(user.getCity());
        response.setPostalCode(user.getPostalCode());
        response.setCountry(user.getCountry());
        response.setRole(user.getRole());
        response.setActive(user.isActive());
        response.setEmailVerified(user.isEmailVerified());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }
}