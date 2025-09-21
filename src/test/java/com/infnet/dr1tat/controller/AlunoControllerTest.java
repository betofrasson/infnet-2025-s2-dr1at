package com.infnet.dr1tat.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infnet.dr1tat.exceptions.Exceptions;
import com.infnet.dr1tat.model.Aluno;
import com.infnet.dr1tat.service.AlunoService;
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

@WebMvcTest(controllers = AlunoController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class AlunoControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean
    private AlunoService alunoService;

    private Aluno aluno;
    private Aluno alunoComId;

    @BeforeEach
    void setup() {
        aluno = new Aluno();
        aluno.setNome("Pedro");
        aluno.setCpf("12345678901");
        aluno.setTelefone("48999991122");
        aluno.setEmail("pedro@gmail.com");
        aluno.setEndereco("Av. Central, 123");

        alunoComId = new Aluno();
        alunoComId.setId(1L);
        alunoComId.setNome(aluno.getNome());
        alunoComId.setCpf(aluno.getCpf());
        alunoComId.setTelefone(aluno.getTelefone());
        alunoComId.setEmail(aluno.getEmail());
        alunoComId.setEndereco(aluno.getEndereco());
    }

    @Test
    void createAlunoSucess201() throws Exception {
        when(alunoService.create(any(Aluno.class))).thenReturn(alunoComId);

        mockMvc.perform(post("/alunos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aluno)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nome", is("Pedro")));

        verify(alunoService).create(any(Aluno.class));
    }

    @Test
    void updateAlunoSucess200() throws Exception {
        when(alunoService.update(any(Aluno.class))).thenReturn(alunoComId);

        mockMvc.perform(put("/alunos/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aluno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nome", is("Pedro")));

        verify(alunoService).update(argThat(a -> a.getId() != null && a.getId().equals(1L)));
    }

    @Test
    void deleteAlunoSucess204() throws Exception {
        doNothing().when(alunoService).delete(1L);

        mockMvc.perform(delete("/alunos/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(alunoService).delete(1L);
    }

    @Test
    void getAlunoSucess200() throws Exception {
        when(alunoService.findById(1L)).thenReturn(alunoComId);

        mockMvc.perform(get("/alunos/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nome", is("Pedro")));

        verify(alunoService).findById(1L);
    }

    @Test
    void getListaAlunos200() throws Exception {
        when(alunoService.findAll()).thenReturn(List.of(alunoComId));

        mockMvc.perform(get("/alunos")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(1)));

        verify(alunoService).findAll();
    }

    @Test
    void getNaoEncontrado404() throws Exception {
        when(alunoService.findById(99L))
            .thenThrow(new Exceptions.ResourceNotFoundException("Aluno não encontrado: 99"));
        mockMvc.perform(get("/alunos/{id}", 99L)
                        .with(csrf()))
            .andExpect(status().isNotFound());
    }
}