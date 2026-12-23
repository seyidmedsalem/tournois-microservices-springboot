
package com.seyid.microapp.equipe.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Equipe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEquipe;
    @NotBlank(message = "Le nom de l'équipe est obligatoire")
    private String nom;
    private String coach;
    private String ville;

    public Equipe() {}

    public Equipe(String nom, String coach, String ville) {
        this.nom = nom;
        this.coach = coach;
        this.ville = ville;
    }

    public Long getIdEquipe() { return idEquipe; }
    public void setIdEquipe(Long idEquipe) { this.idEquipe = idEquipe; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getCoach() { return coach; }
    public void setCoach(String coach) { this.coach = coach; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
}
