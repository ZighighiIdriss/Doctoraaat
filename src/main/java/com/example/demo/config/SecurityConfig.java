package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Nécessaire pour les API REST
            .cors(cors -> cors.configure(http)) // Active le CORS
            .authorizeHttpRequests(auth -> auth
                // Autoriser l'accès public à l'inscription et à la connexion
                .requestMatchers("/api/auth/register", "/api/auth/login").permitAll() 
                // Pour l'instant, garder permitAll() pour tester le reste, 
                // mais à remplacer par .authenticated() plus tard
                .anyRequest().permitAll() 
            );
        
        return http.build();
    }

    // Configuration CORS pour autoriser votre frontend React (Vite)
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:5173") // URL de votre React
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}