package com.seyid.microapp.tournoi.web;

import com.seyid.microapp.tournoi.entity.Tournoi;
import com.seyid.microapp.tournoi.repository.TournoiRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TournoiController.class)
class TournoiControllerTest {
    @Autowired MockMvc mvc;
    @MockBean TournoiRepository repo;

    @Test
    void filtre_par_sport() throws Exception {
        when(repo.findBySportIgnoreCase("football"))
                .thenReturn(List.of(new Tournoi("Coupe", LocalDate.now(), "Football")));
        mvc.perform(get("/tournois").param("sport", "football"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Coupe"));
    }

    @Test
    void refuse_un_tournoi_incomplet() throws Exception {
        mvc.perform(post("/tournois").contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.nom").exists())
                .andExpect(jsonPath("$.erreurs.sport").exists());
    }
}
