package com.example.demo.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.demo.models.Candidat.Pays;
import com.example.demo.repositories.candidat.PaysRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(PaysRepository paysRepository) {
        return args -> {
            if (paysRepository.count() == 0) {
                List<String> countries = Arrays.asList(
                    "Maroc", "France", "Sénégal", "Tunisie", "Algérie", 
                    "Mauritanie", "Côte d'Ivoire", "Belgique", "Canada", "Espagne"
                );
                
                countries.forEach(name -> {
                    Pays p = new Pays();
                    p.setNom(name);
                    paysRepository.save(p);
                });
                
                System.out.println("Base de données initialisée avec " + countries.size() + " pays.");
            }
        };
    }
}
