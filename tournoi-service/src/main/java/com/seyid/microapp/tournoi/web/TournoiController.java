
package com.seyid.microapp.tournoi.web;

import com.seyid.microapp.tournoi.entity.Tournoi;
import com.seyid.microapp.tournoi.repository.TournoiRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tournois")
public class TournoiController {
    private final TournoiRepository repo;
    public TournoiController(TournoiRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Tournoi> all(@RequestParam(required = false) String sport) {
        return sport == null ? repo.findAll() : repo.findBySportIgnoreCase(sport);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tournoi> one(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Tournoi create(@Valid @RequestBody Tournoi t) {
        t.setIdTournois(null); // une création ne doit jamais écraser un enregistrement existant
        return repo.save(t);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tournoi> update(@PathVariable Long id, @Valid @RequestBody Tournoi t) {
        return repo.findById(id).map(ex -> {
            ex.setNom(t.getNom());
            ex.setDateDebut(t.getDateDebut());
            ex.setSport(t.getSport());
            return ResponseEntity.ok(repo.save(ex));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repo.existsById(id)) { repo.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }
}
