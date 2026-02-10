
package com.seyid.microapp.matchs.repository;

import com.seyid.microapp.matchs.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {
    List<Match> findByIdTournois(Long idTournois);
}
