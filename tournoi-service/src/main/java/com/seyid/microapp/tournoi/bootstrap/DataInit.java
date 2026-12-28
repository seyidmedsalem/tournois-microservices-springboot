
package com.seyid.microapp.tournoi.bootstrap;

import com.seyid.microapp.tournoi.entity.Tournoi;
import com.seyid.microapp.tournoi.repository.TournoiRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataInit {
    @Bean
    CommandLineRunner initTournois(TournoiRepository repo){
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Tournoi("Coupe de Nouakchott", LocalDate.now().minusDays(14), "Football"));
                repo.save(new Tournoi("Tournoi d'Été", LocalDate.now().plusDays(30), "Basketball"));
            }
        };
    }
}
