
package com.seyid.microapp.matchs.bootstrap;

import com.seyid.microapp.matchs.entity.Match;
import com.seyid.microapp.matchs.repository.MatchRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataInit {
    @Bean
    CommandLineRunner initMatchs(MatchRepository repo){
        return args -> {
            if (repo.count() == 0) {
                // Scores inventés : tournoi 1 en cours, une dernière journée reste à jouer
                repo.save(match(1L, 1L, 4L, -14, 2, 0));
                repo.save(match(1L, 2L, 3L, -14, 1, 1));
                repo.save(match(1L, 3L, 1L, -7, 2, 3));
                repo.save(match(1L, 4L, 2L, -7, 0, 1));
                repo.save(match(1L, 1L, 2L, 7, null, null));
                repo.save(match(1L, 3L, 4L, 7, null, null));
                repo.save(match(2L, 2L, 3L, 30, null, null));
            }
        };
    }

    private static Match match(Long idTournois, Long idEquipe1, Long idEquipe2, int dansJours,
                               Integer score1, Integer score2) {
        Match m = new Match(idTournois, idEquipe1, idEquipe2, LocalDate.now().plusDays(dansJours).atTime(17, 0));
        m.setScoreEquipe1(score1);
        m.setScoreEquipe2(score2);
        return m;
    }
}
