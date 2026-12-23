package com.seyid.microapp.matchs.service;

import com.seyid.microapp.matchs.dto.CalendrierRequest;
import com.seyid.microapp.matchs.entity.Match;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

class CalendrierServiceTest {
    private static final LocalDateTime DEBUT = LocalDateTime.of(2027, 1, 9, 15, 0);

    @ParameterizedTest
    @CsvSource({"2,false", "3,false", "4,false", "7,false", "8,false", "2,true", "5,true", "6,true"})
    void chaque_paire_se_rencontre_et_personne_ne_joue_deux_fois_par_journee(int n, boolean allerRetour) {
        List<Long> equipes = LongStream.rangeClosed(1, n).boxed().toList();
        List<Match> matchs = new CalendrierService().generer(new CalendrierRequest(1L, equipes, DEBUT, 7, allerRetour));

        assertThat(matchs).hasSize(n * (n - 1) / (allerRetour ? 1 : 2));

        Set<Object> rencontres = new HashSet<>();
        Set<Object> participations = new HashSet<>();
        for (Match m : matchs) {
            List<Long> paire = List.of(m.getIdEquipe1(), m.getIdEquipe2());
            // aller-retour : couple ordonné (domicile, extérieur) ; aller simple : paire
            assertThat(rencontres.add(allerRetour ? paire : Set.copyOf(paire))).isTrue();
            for (Long e : paire) assertThat(participations.add(List.of(e, m.getDateMatch()))).isTrue();
        }
    }
}
