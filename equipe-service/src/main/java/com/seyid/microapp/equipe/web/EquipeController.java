
package com.seyid.microapp.equipe.web;

import com.seyid.microapp.equipe.entity.Equipe;
import com.seyid.microapp.equipe.repository.EquipeRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/equipes")
public class EquipeController {
    private final EquipeRepository repo;
    public EquipeController(EquipeRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Equipe> all(@RequestParam(required = false) String ville) {
        return ville == null ? repo.findAll() : repo.findByVilleIgnoreCase(ville);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Equipe> one(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Equipe create(@Valid @RequestBody Equipe e) {
        e.setIdEquipe(null); // une création ne doit jamais écraser un enregistrement existant
        return repo.save(e);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Equipe> update(@PathVariable Long id, @Valid @RequestBody Equipe e) {
        return repo.findById(id).map(ex -> {
            ex.setNom(e.getNom());
            ex.setCoach(e.getCoach());
            ex.setVille(e.getVille());
            return ResponseEntity.ok(repo.save(ex));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repo.existsById(id)) { repo.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }
}
