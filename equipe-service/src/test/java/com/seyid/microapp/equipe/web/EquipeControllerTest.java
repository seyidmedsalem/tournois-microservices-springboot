
package com.seyid.microapp.equipe.web;

import com.seyid.microapp.equipe.entity.Equipe;
import com.seyid.microapp.equipe.repository.EquipeRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = EquipeController.class)
class EquipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EquipeRepository repo;

    @Test
    void should_list_equipes() throws Exception {
        Mockito.when(repo.findAll()).thenReturn(Arrays.asList(
                new Equipe("FC Nouadhibou", "Coach A", "Nouadhibou"),
                new Equipe("ASC Tevragh-Zeina", "Coach B", "Nouakchott")
        ));

        mockMvc.perform(get("/equipes").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void should_get_one() throws Exception {
        Equipe e = new Equipe("FC Nouadhibou", "Coach A", "Nouadhibou");
        e.setIdEquipe(1L);
        Mockito.when(repo.findById(1L)).thenReturn(Optional.of(e));

        mockMvc.perform(get("/equipes/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("FC Nouadhibou"));
    }
}
