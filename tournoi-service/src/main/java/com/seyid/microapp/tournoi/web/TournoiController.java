
package com.seyid.microapp.tournoi.web;

import com.seyid.microapp.tournoi.entity.Tournoi;
import com.seyid.microapp.tournoi.repository.TournoiRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tournois")
public class TournoiController {
    private final TournoiRepository repo;
    public TournoiController(TournoiRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Tournoi> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Tournoi> one(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Tournoi create(@RequestBody Tournoi t) { return repo.save(t); }

    @PutMapping("/{id}")
    public ResponseEntity<Tournoi> update(@PathVariable Long id, @RequestBody Tournoi t) {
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
