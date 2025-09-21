package com.infnet.dr1tat.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infnet.dr1tat.exceptions.Exceptions;
import com.infnet.dr1tat.model.Disciplina;
import com.infnet.dr1tat.service.DisciplinaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(controllers = DisciplinaController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class DisciplinaControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean
    private DisciplinaService disciplinaService;

    private Disciplina disciplina;
    private Disciplina disciplinaComId;

    @BeforeEach
    void setup() {
        disciplina = new Disciplina();
        disciplina.setCodigo("MT");
        disciplina.setNome("Matemática");

        disciplinaComId = new Disciplina();
        disciplinaComId.setId(1L);
        disciplinaComId.setCodigo("MT");
        disciplinaComId.setNome("Matemática");
    }

    @Test
    void createDisciplinaSucess201() throws Exception {
        when(disciplinaService.create(any(Disciplina.class))).thenReturn(disciplinaComId);

        mockMvc.perform(post("/disciplinas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(disciplina)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.codigo", is("MT")))
                .andExpect(jsonPath("$.nome", is("Matemática")));

        verify(disciplinaService).create(any(Disciplina.class));
    }

    @Test
    void updateDisciplinaSucess200() throws Exception {
        when(disciplinaService.update(any(Disciplina.class))).thenReturn(disciplinaComId);

        mockMvc.perform(put("/disciplinas/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(disciplina)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.codigo", is("MT")))
                .andExpect(jsonPath("$.nome", is("Matemática")));

        verify(disciplinaService).update(argThat(d -> d.getId() != null && d.getId().equals(1L)));
    }

    @Test
    void deleteDisciplinaSucess204() throws Exception {
        doNothing().when(disciplinaService).delete(1L);

        mockMvc.perform(delete("/disciplinas/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(disciplinaService).delete(1L);
    }

    @Test
    void getDisciplinaSucess200() throws Exception {
        when(disciplinaService.findById(1L)).thenReturn(disciplinaComId);

        mockMvc.perform(get("/disciplinas/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.codigo", is("MT")))
                .andExpect(jsonPath("$.nome", is("Matemática")));

        verify(disciplinaService).findById(1L);
    }

    @Test
    void getListaDisciplinas200() throws Exception {
        when(disciplinaService.findAll()).thenReturn(List.of(disciplinaComId));

        mockMvc.perform(get("/disciplinas")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].codigo", is("MT")));

        verify(disciplinaService).findAll();
    }

    @Test
    void getNaoEncontrado404() throws Exception {
        when(disciplinaService.findById(99L))
            .thenThrow(new Exceptions.ResourceNotFoundException("Disciplina não encontrada: 99"));
        mockMvc.perform(get("/disciplinas/{id}", 99L)
                        .with(csrf()))
            .andExpect(status().isNotFound());
    }
}