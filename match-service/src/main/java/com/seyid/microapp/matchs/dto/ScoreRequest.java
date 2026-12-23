package com.seyid.microapp.matchs.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ScoreRequest(
        @NotNull @PositiveOrZero Integer scoreEquipe1,
        @NotNull @PositiveOrZero Integer scoreEquipe2) {}
