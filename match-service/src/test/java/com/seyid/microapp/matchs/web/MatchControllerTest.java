package com.seyid.microapp.matchs.web;

import com.seyid.microapp.matchs.entity.Match;
import com.seyid.microapp.matchs.feign.EquipeFeignClient;
import com.seyid.microapp.matchs.feign.TournoiFeignClient;
import com.seyid.microapp.matchs.repository.MatchRepository;
import com.seyid.microapp.matchs.service.*;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MatchController.class)
@Import({ReferenceService.class, CalendrierService.class, ClassementService.class})
class MatchControllerTest {
    @Autowired MockMvc mvc;
    @MockBean MatchRepository repo;
    @MockBean EquipeFeignClient equipes;
    @MockBean TournoiFeignClient tournois;

    private static final String MATCH = """
            {"idTournois":1,"idEquipe1":%d,"idEquipe2":%d,"dateMatch":"2027-01-09T15:00:00"}""";
    private static final String CALENDRIER = """
            {"idTournois":1,"idEquipes":[1,2,3],"premiereJournee":"2027-01-09T15:00:00"}""";

    private final Match existant = new Match(1L, 1L, 2L, LocalDateTime.now());

    @Test
    void la_saisie_du_score_termine_le_match() throws Exception {
        when(repo.findById(1L)).thenReturn(Optional.of(existant));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        mvc.perform(patch("/matchs/1/score").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scoreEquipe1\":2,\"scoreEquipe2\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("TERMINE"));
    }

    @Test
    void refuse_un_score_negatif() throws Exception {
        mvc.perform(patch("/matchs/1/score").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scoreEquipe1\":-2,\"scoreEquipe2\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.scoreEquipe1").exists());
    }

    @Test
    void refuse_une_equipe_contre_elle_meme() throws Exception {
        creer(1, 1, 400);
    }

    @Test
    void refuse_une_equipe_inexistante() throws Exception {
        when(equipes.getEquipeById(9L)).thenThrow(new FeignException.NotFound("404",
                Request.create(Request.HttpMethod.GET, "/equipes/9", Map.of(), null, null, null), null, Map.of()));
        creer(1, 9, 400);
    }

    @Test
    void renvoie_503_si_un_service_est_injoignable() throws Exception {
        when(tournois.getTournoiById(1L)).thenThrow(new RuntimeException("down"));
        creer(1, 2, 503);
    }

    private void creer(int e1, int e2, int statut) throws Exception {
        mvc.perform(post("/matchs").contentType(MediaType.APPLICATION_JSON).content(MATCH.formatted(e1, e2)))
                .andExpect(status().is(statut));
        verify(repo, never()).save(any());
    }

    @Test
    void genere_le_calendrier_une_seule_fois() throws Exception {
        when(repo.saveAll(any())).thenAnswer(i -> i.getArgument(0));
        mvc.perform(post("/matchs/calendrier").contentType(MediaType.APPLICATION_JSON).content(CALENDRIER))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(3));

        when(repo.findByIdTournois(1L)).thenReturn(List.of(existant));
        mvc.perform(post("/matchs/calendrier").contentType(MediaType.APPLICATION_JSON).content(CALENDRIER))
                .andExpect(status().isConflict());
    }

    @Test
    void le_detail_reste_disponible_si_equipe_service_est_en_panne() throws Exception {
        when(repo.findById(1L)).thenReturn(Optional.of(existant));
        when(equipes.getEquipeById(any())).thenThrow(new RuntimeException("down"));
        mvc.perform(get("/matchs/1/detail"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.warning").exists());
    }
}
