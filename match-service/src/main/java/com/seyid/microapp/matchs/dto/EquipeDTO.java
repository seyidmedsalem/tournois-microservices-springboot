
package com.seyid.microapp.matchs.dto;

public class EquipeDTO {
    private Long idEquipe;
    private String nom;
    private String coach;
    private String ville;

    public Long getIdEquipe() { return idEquipe; }
    public void setIdEquipe(Long idEquipe) { this.idEquipe = idEquipe; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getCoach() { return coach; }
    public void setCoach(String coach) { this.coach = coach; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
}
