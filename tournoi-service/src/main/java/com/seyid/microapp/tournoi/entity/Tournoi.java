
package com.seyid.microapp.tournoi.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Tournoi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTournois;
    private String nom;
    private LocalDate dateDebut;
    private String sport;

    public Tournoi() {}
    public Tournoi(String nom, LocalDate dateDebut, String sport) {
        this.nom = nom; this.dateDebut = dateDebut; this.sport = sport;
    }

    public Long getIdTournois() { return idTournois; }
    public void setIdTournois(Long idTournois) { this.idTournois = idTournois; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
}
