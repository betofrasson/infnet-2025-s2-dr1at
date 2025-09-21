package com.infnet.dr1tat.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infnet.dr1tat.model.Aluno;
import com.infnet.dr1tat.model.Disciplina;
import com.infnet.dr1tat.model.AlunoDisciplina;
import com.infnet.dr1tat.service.AlunoDisciplinaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AlunoDisciplinaController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class AlunoDisciplinaControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean
    private AlunoDisciplinaService alunoDisciplinaService;

    private Aluno aluno;
    private Disciplina disciplina;
    private AlunoDisciplina vinculo;

    static class DisciplinaRequest {
        private Long alunoId;
        private Long disciplinaId;
        public DisciplinaRequest() {}
        public DisciplinaRequest(Long alunoId, Long disciplinaId) { this.alunoId = alunoId; this.disciplinaId = disciplinaId; }
        public Long getAlunoId() { return alunoId; }
        public void setAlunoId(Long alunoId) { this.alunoId = alunoId; }
        public Long getDisciplinaId() { return disciplinaId; }
        public void setDisciplinaId(Long disciplinaId) { this.disciplinaId = disciplinaId; }
    }

    @BeforeEach
    void setup() {
        aluno = new Aluno();
        aluno.setId(10L);
        aluno.setNome("Ana");

        disciplina = new Disciplina();
        disciplina.setId(20L);
        disciplina.setCodigo("MT");
        disciplina.setNome("Matemática");

        vinculo = new AlunoDisciplina();
        vinculo.setAluno(aluno);
        vinculo.setDisciplina(disciplina);
    }

    @Test
    void vincularSucess201() throws Exception {
        when(alunoDisciplinaService.vincularAlunoDisciplina(10L, 20L)).thenReturn(vinculo);

        var body = objectMapper.writeValueAsString(new DisciplinaRequest(10L, 20L));

        mockMvc.perform(post("/matricula/vincular")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.aluno.id", is(10)))
                .andExpect(jsonPath("$.disciplina.id", is(20)))
                .andExpect(jsonPath("$.disciplina.codigo", is("MT")));

        verify(alunoDisciplinaService).vincularAlunoDisciplina(10L, 20L);
    }

    @Test
    void desvincularSucess204() throws Exception {
        doNothing().when(alunoDisciplinaService).desvincularAlunoDisciplina(10L, 20L);

        var body = objectMapper.writeValueAsString(new DisciplinaRequest(10L, 20L));

        mockMvc.perform(post("/matricula/desvincular")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent());

        verify(alunoDisciplinaService).desvincularAlunoDisciplina(10L, 20L);
    }

    @Test
    void listarAlunoDisciplinaSucess200() throws Exception {
        when(alunoDisciplinaService.listarAlunosDaDisciplina(20L)).thenReturn(List.of(vinculo));

        mockMvc.perform(get("/matricula/disciplina/{disciplinaId}", 20L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].aluno.id", is(10)))
                .andExpect(jsonPath("$[0].disciplina.id", is(20)));

        verify(alunoDisciplinaService).listarAlunosDaDisciplina(20L);
    }

    @Test
    void listarDisciplinaAlunoSucess200() throws Exception {
        when(alunoDisciplinaService.listarDisciplinasDoAluno(10L)).thenReturn(List.of(vinculo));

        mockMvc.perform(get("/matricula/aluno/{alunoId}", 10L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].aluno.id", is(10)))
                .andExpect(jsonPath("$[0].disciplina.id", is(20)));

        verify(alunoDisciplinaService).listarDisciplinasDoAluno(10L);
    }
}