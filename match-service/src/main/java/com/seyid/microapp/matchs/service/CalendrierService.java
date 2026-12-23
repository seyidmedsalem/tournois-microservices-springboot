package com.seyid.microapp.matchs.service;

import com.seyid.microapp.matchs.dto.CalendrierRequest;
import com.seyid.microapp.matchs.entity.Match;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Génère un championnat où chaque équipe rencontre toutes les autres (méthode du cercle). */
@Service
public class CalendrierService {

    public List<Match> generer(CalendrierRequest req) {
        List<Long> equipes = new ArrayList<>(req.idEquipes());
        if (equipes.size() % 2 != 0) equipes.add(null); // null = équipe exempte de la journée
        int n = equipes.size();
        int journees = n - 1;

        List<Match> matchs = new ArrayList<>();
        for (int j = 0; j < journees; j++) {
            for (int i = 0; i < n / 2; i++) {
                Long a = equipes.get(i);
                Long b = equipes.get(n - 1 - i);
                if (a == null || b == null) continue;
                // L'équipe fixe (i = 0) alterne domicile / extérieur
                boolean inverser = i == 0 && j % 2 == 1;
                Long domicile = inverser ? b : a;
                Long exterieur = inverser ? a : b;
                matchs.add(new Match(req.idTournois(), domicile, exterieur, date(req, j)));
                if (req.allerRetour()) {
                    matchs.add(new Match(req.idTournois(), exterieur, domicile, date(req, j + journees)));
                }
            }
            // La première équipe reste fixe, les autres tournent d'un cran
            Collections.rotate(equipes.subList(1, n), 1);
        }
        matchs.sort((x, y) -> x.getDateMatch().compareTo(y.getDateMatch()));
        return matchs;
    }

    private LocalDateTime date(CalendrierRequest req, int journee) {
        return req.premiereJournee().plusDays((long) journee * req.intervalleJours());
    }
}
