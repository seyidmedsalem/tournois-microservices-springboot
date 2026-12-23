package com.seyid.microapp.matchs.web;

import com.seyid.microapp.matchs.dto.*;
import com.seyid.microapp.matchs.entity.Match;
import com.seyid.microapp.matchs.entity.StatutMatch;
import com.seyid.microapp.matchs.feign.EquipeFeignClient;
import com.seyid.microapp.matchs.feign.TournoiFeignClient;
import com.seyid.microapp.matchs.repository.MatchRepository;
import com.seyid.microapp.matchs.service.CalendrierService;
import com.seyid.microapp.matchs.service.ClassementService;
import com.seyid.microapp.matchs.service.ReferenceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/matchs")
public class MatchController {
    private final MatchRepository repo;
    private final EquipeFeignClient equipeClient;
    private final TournoiFeignClient tournoiClient;
    private final ReferenceService references;
    private final CalendrierService calendrier;
    private final ClassementService classement;

    public MatchController(MatchRepository repo, EquipeFeignClient equipeClient, TournoiFeignClient tournoiClient,
                           ReferenceService references, CalendrierService calendrier, ClassementService classement) {
        this.repo = repo; this.equipeClient = equipeClient; this.tournoiClient = tournoiClient;
        this.references = references; this.calendrier = calendrier; this.classement = classement;
    }

    @GetMapping
    public List<Match> all(@RequestParam(required = false) Long idTournois,
                           @RequestParam(required = false) Long idEquipe,
                           @RequestParam(required = false) StatutMatch statut) {
        List<Match> matchs = idTournois == null ? repo.findAll() : repo.findByIdTournois(idTournois);
        return matchs.stream()
                .filter(m -> idEquipe == null || idEquipe.equals(m.getIdEquipe1()) || idEquipe.equals(m.getIdEquipe2()))
                .filter(m -> statut == null || statut == m.getStatut())
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Match> one(@PathVariable Long id){
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Match create(@Valid @RequestBody Match m){
        verifier(m);
        m.setIdMatch(null); // une création ne doit jamais écraser un enregistrement existant
        return repo.save(m);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Match> update(@PathVariable Long id, @Valid @RequestBody Match m){
        return repo.findById(id).map(ex -> {
            verifier(m);
            ex.setIdTournois(m.getIdTournois());
            ex.setIdEquipe1(m.getIdEquipe1());
            ex.setIdEquipe2(m.getIdEquipe2());
            ex.setDateMatch(m.getDateMatch());
            ex.setScoreEquipe1(m.getScoreEquipe1());
            ex.setScoreEquipe2(m.getScoreEquipe2());
            return ResponseEntity.ok(repo.save(ex));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Saisit (ou corrige) le résultat : le match passe à TERMINE. */
    @PatchMapping("/{id}/score")
    public ResponseEntity<Match> score(@PathVariable Long id, @Valid @RequestBody ScoreRequest score){
        return repo.findById(id).map(m -> {
            m.setScoreEquipe1(score.scoreEquipe1());
            m.setScoreEquipe2(score.scoreEquipe2());
            return ResponseEntity.ok(repo.save(m));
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
            res.put("equipe1", references.lire(() -> equipeClient.getEquipeById(m.getIdEquipe1())));
            res.put("equipe2", references.lire(() -> equipeClient.getEquipeById(m.getIdEquipe2())));
            res.put("tournoi", references.lire(() -> tournoiClient.getTournoiById(m.getIdTournois())));
            if (res.containsValue(null)) {
                res.put("warning", "Certains détails n'ont pas pu être récupérés via Feign");
            }
            return ResponseEntity.ok(res);
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Génère toutes les rencontres d'un tournoi qui n'a pas encore de match. */
    @PostMapping("/calendrier")
    @ResponseStatus(HttpStatus.CREATED)
    public List<Match> genererCalendrier(@Valid @RequestBody CalendrierRequest req) {
        if (new HashSet<>(req.idEquipes()).size() != req.idEquipes().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une équipe est présente plusieurs fois");
        }
        if (!repo.findByIdTournois(req.idTournois()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce tournoi a déjà des matchs");
        }
        references.verifier(req.idTournois(), req.idEquipes());
        return repo.saveAll(calendrier.generer(req));
    }

    @GetMapping("/classement/{idTournois}")
    public List<LigneClassement> classement(@PathVariable Long idTournois) {
        return classement.calculer(repo.findByIdTournois(idTournois),
                id -> references.lire(() -> equipeClient.getEquipeById(id).getNom()));
    }

    private void verifier(Match m) {
        if (m.getIdEquipe1().equals(m.getIdEquipe2())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une équipe ne peut pas jouer contre elle-même");
        }
        if ((m.getScoreEquipe1() == null) != (m.getScoreEquipe2() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Renseigner les deux scores ou aucun");
        }
        references.verifier(m.getIdTournois(), List.of(m.getIdEquipe1(), m.getIdEquipe2()));
    }
}
