package br.com.roadmap;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.roadmap.domain.Enums.Nivel;
import br.com.roadmap.domain.Trilha;
import br.com.roadmap.exception.RegraDeNegocioException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FluxoCompletoTest {

    @Autowired MockMvc mvc;

    // ---------- teste unitario de dominio (rapido, sem Spring) ----------
    @Test
    void trilhaSemTopicoNaoPodeSerPublicada() {
        var trilha = new Trilha("T", "D", Nivel.INICIANTE);
        assertThrows(RegraDeNegocioException.class, trilha::publicar);
    }

    @Test
    void topicosEntramEmOrdemSequencial() {
        var trilha = new Trilha("T", "D", Nivel.INICIANTE);
        trilha.adicionarTopico("A", null, 2);
        trilha.adicionarTopico("B", null, 3);
        assertThat(trilha.getTopicos()).extracting("ordem").containsExactly(1, 2);
        assertThat(trilha.totalHorasEstimadas()).isEqualTo(5);
    }

    // ---------- teste de integracao ponta a ponta ----------
    @Test
    void listaTrilhasPublicasSemLogin() throws Exception {
        mvc.perform(get("/api/trilhas")).andExpect(status().isOk());
    }

    @Test
    void endpointProtegidoExigeToken() throws Exception {
        mvc.perform(get("/api/matriculas")).andExpect(status().isUnauthorized());
    }

    @Test
    void registroMatriculaEProgressoRespeitamRegras() throws Exception {
        String corpo = "{\"nome\":\"Ana\",\"email\":\"ana@teste.com\",\"senha\":\"senha12345\"}";
        var resp = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String token = resp.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");

        // RN01: e-mail duplicado
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(post("/api/matriculas/trilha/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());
        // RN03: matricula duplicada
        mvc.perform(post("/api/matriculas/trilha/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnprocessableEntity());

        // RN07: nao pode concluir o topico 2 sem concluir o 1 (topicos 1 e 2 da trilha 1)
        String concluir = "{\"status\":\"CONCLUIDO\",\"horasAdicionais\":2}";
        mvc.perform(put("/api/matriculas/trilha/1/topicos/2").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(concluir))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(put("/api/matriculas/trilha/1/topicos/1").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(concluir))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.percentual").value(20));

        // aluno nao acessa relatorio administrativo
        mvc.perform(get("/api/relatorios/resumo").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/relatorios/meu-progresso.md").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
