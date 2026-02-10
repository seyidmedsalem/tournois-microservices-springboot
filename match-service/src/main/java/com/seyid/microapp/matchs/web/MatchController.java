
package com.seyid.microapp.matchs.web;

import com.seyid.microapp.matchs.dto.EquipeDTO;
import com.seyid.microapp.matchs.dto.TournoiDTO;
import com.seyid.microapp.matchs.entity.Match;
import com.seyid.microapp.matchs.feign.EquipeFeignClient;
import com.seyid.microapp.matchs.feign.TournoiFeignClient;
import com.seyid.microapp.matchs.repository.MatchRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/matchs")
public class MatchController {
    private final MatchRepository repo;
    private final EquipeFeignClient equipeClient;
    private final TournoiFeignClient tournoiClient;

    public MatchController(MatchRepository repo, EquipeFeignClient equipeClient, TournoiFeignClient tournoiClient) {
        this.repo = repo; this.equipeClient = equipeClient; this.tournoiClient = tournoiClient;
    }

    @GetMapping
    public List<Match> all(){ return repo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Match> one(@PathVariable Long id){
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Match create(@RequestBody Match m){ return repo.save(m); }

    @PutMapping("/{id}")
    public ResponseEntity<Match> update(@PathVariable Long id, @RequestBody Match m){
        return repo.findById(id).map(ex -> {
            ex.setIdTournois(m.getIdTournois());
            ex.setIdEquipe1(m.getIdEquipe1());
            ex.setIdEquipe2(m.getIdEquipe2());
            ex.setDateMatch(m.getDateMatch());
            ex.setScoreEquipe1(m.getScoreEquipe1());
            ex.setScoreEquipe2(m.getScoreEquipe2());
            return ResponseEntity.ok(repo.save(ex));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        if (repo.existsById(id)) { repo.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/detail")
    public ResponseEntity<Map<String, Object>> detail(@PathVariable Long id){
        return repo.findById(id).map(m -> {
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("match", m);
            try {
                EquipeDTO e1 = equipeClient.getEquipeById(m.getIdEquipe1());
                EquipeDTO e2 = equipeClient.getEquipeById(m.getIdEquipe2());
                TournoiDTO t = tournoiClient.getTournoiById(m.getIdTournois());
                res.put("equipe1", e1);
                res.put("equipe2", e2);
                res.put("tournoi", t);
            } catch (Exception ex) {
                res.put("warning", "Impossible de récupérer certains détails via Feign: " + ex.getMessage());
            }
            return ResponseEntity.ok(res);
        }).orElse(ResponseEntity.notFound().build());
    }
}
