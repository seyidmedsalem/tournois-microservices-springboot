package com.seyid.microapp.matchs.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

/** Demande de génération d'un calendrier ; intervalleJours vaut 7 par défaut. */
public record CalendrierRequest(
        @NotNull Long idTournois,
        @NotNull @Size(min = 2, max = 64) List<@NotNull Long> idEquipes,
        @NotNull LocalDateTime premiereJournee,
        @Positive Integer intervalleJours,
        boolean allerRetour) {

    public CalendrierRequest {
        if (intervalleJours == null) intervalleJours = 7;
    }
}
