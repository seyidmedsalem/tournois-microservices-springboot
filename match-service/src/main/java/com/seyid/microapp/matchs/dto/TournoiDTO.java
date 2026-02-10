
package com.seyid.microapp.matchs.dto;

import java.time.LocalDate;

public class TournoiDTO {
    private Long idTournois;
    private String nom;
    private LocalDate dateDebut;
    private String sport;

    public Long getIdTournois() { return idTournois; }
    public void setIdTournois(Long idTournois) { this.idTournois = idTournois; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
}
