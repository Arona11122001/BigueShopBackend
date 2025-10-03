package arona.commerce.vente.bigueshop.controller;

import arona.commerce.vente.bigueshop.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Contrôleur pour la gestion des uploads de fichiers
 */
@RestController
@RequestMapping("/api/upload")
@Tag(name = "Upload", description = "API pour l'upload de fichiers")
public class FileUploadController {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Value("${app.upload.max-size:5242880}") // 5MB par défaut
    private long maxFileSize;

    private final List<String> allowedImageTypes = Arrays.asList(
        "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );

    private final List<String> allowedImageExtensions = Arrays.asList(
        ".jpg", ".jpeg", ".png", ".gif", ".webp", ".jfif"
    );

    @PostMapping("/image")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Upload d'image", description = "Upload une image pour les produits ou catégories")
    public ResponseEntity<ApiResponse> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "product") String type) {
        
        try {
            // Validation du fichier
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Le fichier est vide"));
            }

            // Vérification de la taille
            if (file.getSize() > maxFileSize) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Le fichier est trop volumineux (max 5MB)"));
            }

            // Vérification du type MIME
            String contentType = file.getContentType();
            if (contentType == null || !allowedImageTypes.contains(contentType.toLowerCase())) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Type de fichier non autorisé. Formats acceptés: JPG, JPEG, PNG, GIF, WebP"));
            }

            // Vérification de l'extension
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Nom de fichier invalide"));
            }

            String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            if (!allowedImageExtensions.contains(extension)) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Extension de fichier non autorisée"));
            }

            // Création du répertoire de destination
            Path uploadPath = Paths.get(uploadDir, type);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Génération d'un nom unique pour le fichier
            String uniqueFilename = UUID.randomUUID().toString() + extension;
            Path filePath = uploadPath.resolve(uniqueFilename);

            // Sauvegarde du fichier
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Construction de l'URL d'accès
            String fileUrl = "/uploads/" + type + "/" + uniqueFilename;

            return ResponseEntity.ok(ApiResponse.success("Image uploadée avec succès", fileUrl));

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("Erreur lors de l'upload: " + e.getMessage()));
        }
    }

    @DeleteMapping("/image")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Suppression d'image", description = "Supprime une image uploadée")
    public ResponseEntity<ApiResponse> deleteImage(@RequestParam("url") String imageUrl) {
        try {
            // Extraire le chemin relatif de l'URL
            if (imageUrl.startsWith("/uploads/")) {
                String relativePath = imageUrl.substring("/uploads/".length());
                Path filePath = Paths.get(uploadDir, relativePath);
                
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                    return ResponseEntity.ok(ApiResponse.success("Image supprimée avec succès", null));
                } else {
                    return ResponseEntity.notFound().build();
                }
            } else {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("URL d'image invalide"));
            }
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("Erreur lors de la suppression: " + e.getMessage()));
        }
    }
}