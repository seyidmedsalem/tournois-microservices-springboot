package com.seyid.microapp.matchs.dto;

/** nomEquipe est null si equipe-service est injoignable. */
public record LigneClassement(int rang, Long idEquipe, String nomEquipe, int joues, int gagnes, int nuls,
                              int perdus, int marques, int encaisses, int difference, int points) {}
