
package com.seyid.microapp.tournoi.repository;

import com.seyid.microapp.tournoi.entity.Tournoi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TournoiRepository extends JpaRepository<Tournoi, Long> {
    List<Tournoi> findBySportIgnoreCase(String sport);
}
