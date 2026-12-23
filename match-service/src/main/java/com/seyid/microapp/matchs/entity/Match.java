
package com.seyid.microapp.matchs.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMatch;
    @NotNull
    private Long idTournois;
    @NotNull
    private Long idEquipe1;
    @NotNull
    private Long idEquipe2;
    @NotNull
    private LocalDateTime dateMatch;
    @PositiveOrZero
    private Integer scoreEquipe1;
    @PositiveOrZero
    private Integer scoreEquipe2;

    public Match() {}

    public Match(Long idTournois, Long idEquipe1, Long idEquipe2, LocalDateTime dateMatch) {
        this.idTournois = idTournois;
        this.idEquipe1 = idEquipe1;
        this.idEquipe2 = idEquipe2;
        this.dateMatch = dateMatch;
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

    /** Déduit des scores : un match est terminé dès que les deux scores sont saisis. */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public StatutMatch getStatut() {
        return scoreEquipe1 != null && scoreEquipe2 != null ? StatutMatch.TERMINE : StatutMatch.PLANIFIE;
    }
}
