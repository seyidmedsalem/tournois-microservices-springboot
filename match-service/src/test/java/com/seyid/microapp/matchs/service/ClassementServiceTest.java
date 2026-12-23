package com.seyid.microapp.matchs.service;

import com.seyid.microapp.matchs.dto.LigneClassement;
import com.seyid.microapp.matchs.entity.Match;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ClassementServiceTest {

    private Match match(long e1, long e2, Integer s1, Integer s2) {
        Match m = new Match(1L, e1, e2, LocalDateTime.now());
        m.setScoreEquipe1(s1);
        m.setScoreEquipe2(s2);
        return m;
    }

    @Test
    void classe_par_points_puis_difference_et_ignore_les_matchs_non_joues() {
        List<LigneClassement> c = new ClassementService().calculer(List.of(
                match(1, 2, 1, 0),
                match(3, 4, 5, 1),
                match(1, 3, 2, 2),
                match(2, 4, null, null)), id -> "E" + id);

        assertThat(c).extracting(LigneClassement::idEquipe).containsExactly(3L, 1L, 2L, 4L);
        assertThat(c.get(0)).isEqualTo(new LigneClassement(1, 3L, "E3", 2, 1, 1, 0, 7, 3, 4, 4));
        assertThat(c.get(3).joues()).isEqualTo(1);
    }

    @Test
    void sans_match_le_classement_est_vide() {
        assertThat(new ClassementService().calculer(List.of(), id -> null)).isEmpty();
    }
}
