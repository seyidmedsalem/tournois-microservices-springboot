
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
                repo.save(new Equipe("FC Nouadhibou", "Coach A", "Nouadhibou"));
                repo.save(new Equipe("ASC Tevragh-Zeina", "Coach B", "Nouakchott"));
                repo.save(new Equipe("Nouakchott Kings", "Coach C", "Nouakchott"));
                repo.save(new Equipe("ASC Ksar", "Coach D", "Nouakchott"));
                repo.save(new Equipe("ASC SNIM", "Coach E", "Nouadhibou"));
                repo.save(new Equipe("AS Garde Nationale", "Coach F", "Nouakchott"));
            }
        };
    }
}
