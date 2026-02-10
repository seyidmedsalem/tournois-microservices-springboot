
package com.seyid.microapp.matchs.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMatch;
    private Long idTournois;
    private Long idEquipe1;
    private Long idEquipe2;
    private LocalDateTime dateMatch;
    private Integer scoreEquipe1;
    private Integer scoreEquipe2;

    public Match() {}

    public Match(Long idTournois, Long idEquipe1, Long idEquipe2, LocalDateTime dateMatch) {
        this.idTournois = idTournois;
        this.idEquipe1 = idEquipe1;
        this.idEquipe2 = idEquipe2;
        this.dateMatch = dateMatch;
        this.scoreEquipe1 = 0;
        this.scoreEquipe2 = 0;
    }

    public Long getIdMatch() { return idMatch; }
    public void setIdMatch(Long idMatch) { this.idMatch = idMatch; }
    public Long getIdTournois() { return idTournois; }
    public void setIdTournois(Long idTournois) { this.idTournois = idTournois; }
    public Long getIdEquipe1() { return idEquipe1; }
    public void setIdEquipe1(Long idEquipe1) { this.idEquipe1 = idEquipe1; }
    public Long getIdEquipe2() { return idEquipe2; }
    public void setIdEquipe2(Long idEquipe2) { this.idEquipe2 = idEquipe2; }
    public LocalDateTime getDateMatch() { return dateMatch; }
    public void setDateMatch(LocalDateTime dateMatch) { this.dateMatch = dateMatch; }
    public Integer getScoreEquipe1() { return scoreEquipe1; }
    public void setScoreEquipe1(Integer scoreEquipe1) { this.scoreEquipe1 = scoreEquipe1; }
    public Integer getScoreEquipe2() { return scoreEquipe2; }
    public void setScoreEquipe2(Integer scoreEquipe2) { this.scoreEquipe2 = scoreEquipe2; }
}
