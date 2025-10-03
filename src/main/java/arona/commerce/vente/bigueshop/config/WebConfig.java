package arona.commerce.vente.bigueshop.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration pour CORS et OpenAPI/Swagger
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
        

    /**
     * Configuration CORS pour permettre les requêtes depuis le frontend
     */
      
        
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("http://localhost:3000") // Frontend React en développement
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * Configuration OpenAPI/Swagger pour la documentation de l'API
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Bigue Shop API")
                        .version("1.0.0")
                        .description("API REST pour la plateforme e-commerce Bigue Shop - " +
                                   "Une plateforme permettant la vente d'habits cousus à la main")
                        .contact(new Contact()
                                .name("Équipe Bigue Shop")
                                .email("contact@bigueshop.com")
                                .url("https://bigueshop.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Token"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Token",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Token d'authentification JWT. Format: Bearer {token}")));
    }
}