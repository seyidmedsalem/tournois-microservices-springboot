package com.seyid.microapp.matchs.service;

import com.seyid.microapp.matchs.dto.LigneClassement;
import com.seyid.microapp.matchs.entity.Match;
import com.seyid.microapp.matchs.entity.StatutMatch;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;

/** Victoire 3 pts, nul 1 pt ; départage : différence, points marqués, puis identifiant. */
@Service
public class ClassementService {

    private static class Bilan {
        int gagnes, nuls, perdus, marques, encaisses;

        void ajouter(int pour, int contre) {
            marques += pour;
            encaisses += contre;
            if (pour > contre) gagnes++;
            else if (pour == contre) nuls++;
            else perdus++;
        }
        int points() { return 3 * gagnes + nuls; }
        int difference() { return marques - encaisses; }
    }

    public List<LigneClassement> calculer(List<Match> matchs, Function<Long, String> nomEquipe) {
        Map<Long, Bilan> bilans = new TreeMap<>();
        for (Match m : matchs) {
            // Les équipes sans match joué apparaissent aussi, avec 0 point
            Bilan b1 = bilans.computeIfAbsent(m.getIdEquipe1(), k -> new Bilan());
            Bilan b2 = bilans.computeIfAbsent(m.getIdEquipe2(), k -> new Bilan());
            if (m.getStatut() != StatutMatch.TERMINE) continue;
            b1.ajouter(m.getScoreEquipe1(), m.getScoreEquipe2());
            b2.ajouter(m.getScoreEquipe2(), m.getScoreEquipe1());
        }

        List<Map.Entry<Long, Bilan>> tri = new ArrayList<>(bilans.entrySet());
        tri.sort(Comparator.comparing(Map.Entry<Long, Bilan>::getValue,
                Comparator.comparingInt(Bilan::points)
                        .thenComparingInt(Bilan::difference)
                        .thenComparingInt(b -> b.marques).reversed()));

        List<LigneClassement> lignes = new ArrayList<>();
        for (Map.Entry<Long, Bilan> e : tri) {
            Bilan b = e.getValue();
            lignes.add(new LigneClassement(lignes.size() + 1, e.getKey(), nomEquipe.apply(e.getKey()),
                    b.gagnes + b.nuls + b.perdus, b.gagnes, b.nuls, b.perdus,
                    b.marques, b.encaisses, b.difference(), b.points()));
        }
        return lignes;
    }
}
