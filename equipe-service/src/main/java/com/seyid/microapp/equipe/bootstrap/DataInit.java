
package com.seyid.microapp.equipe.bootstrap;

import com.seyid.microapp.equipe.entity.Equipe;
import com.seyid.microapp.equipe.repository.EquipeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInit {
    @Bean
    CommandLineRunner initEquipes(EquipeRepository repo){
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Equipe("Lions Rabat", "Coach A", "Rabat"));
                repo.save(new Equipe("Atlas Casa", "Coach B", "Casablanca"));
                repo.save(new Equipe("Fennecs Fès", "Coach C", "Fès"));
            }
        };
    }
}
