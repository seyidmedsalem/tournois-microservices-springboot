
package com.seyid.microapp.equipe.repository;

import com.seyid.microapp.equipe.entity.Equipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipeRepository extends JpaRepository<Equipe, Long> {
    List<Equipe> findByVilleIgnoreCase(String ville);
}
