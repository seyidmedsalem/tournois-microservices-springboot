
package com.seyid.microapp.matchs.bootstrap;

import com.seyid.microapp.matchs.entity.Match;
import com.seyid.microapp.matchs.repository.MatchRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
public class DataInit {
    @Bean
    CommandLineRunner initMatchs(MatchRepository repo){
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Match(1L, 1L, 2L, LocalDateTime.now().plusDays(15)));
                repo.save(new Match(2L, 2L, 3L, LocalDateTime.now().plusDays(20)));
            }
        };
    }
}
