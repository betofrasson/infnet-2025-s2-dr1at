package com.infnet.dr1tat.service;

import com.infnet.dr1tat.exceptions.Exceptions;
import com.infnet.dr1tat.model.Aluno;
import com.infnet.dr1tat.repository.AlunoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

class AlunoServiceTest {

    @Mock
    private AlunoRepository alunoRepository;

    @InjectMocks
    private AlunoService alunoService;

    private Aluno aluno;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        aluno = new Aluno();
        aluno.setId(1L);
        aluno.setNome("Pedro");
        aluno.setCpf("12345678901");
        aluno.setTelefone("48999991122");
        aluno.setEmail("pedro@gmail.com");
        aluno.setEndereco("Av. Central, 123");
    }

    @Test
    void cadastrarAluno() {
        when(alunoRepository.save(aluno)).thenReturn(aluno);

        Aluno salvo = alunoService.create(aluno);

        assertNotNull(salvo);
        assertEquals("Pedro", salvo.getNome());
        verify(alunoRepository, times(1)).save(aluno);
    }

    @Test
    void alterarAluno() {
        Aluno atualizado = new Aluno();
        atualizado.setId(1L);
        atualizado.setNome("Maria");
        atualizado.setCpf("98765432100");
        atualizado.setTelefone("48911112222");
        atualizado.setEmail("maria@gmail.com");
        atualizado.setEndereco("Rua B, 456");

        when(alunoRepository.findById(1L)).thenReturn(Optional.of(aluno));
        when(alunoRepository.save(any(Aluno.class))).thenAnswer(inv -> inv.getArgument(0));

        Aluno result = alunoService.update(atualizado);

        assertEquals("Maria", result.getNome());
        assertEquals("98765432100", result.getCpf());
        verify(alunoRepository).findById(1L);
        verify(alunoRepository).save(any(Aluno.class));
    }

    @Test
    void removerAluno() {
        doNothing().when(alunoRepository).deleteById(1L);

        alunoService.delete(1L);

        verify(alunoRepository, times(1)).deleteById(1L);
    }

    @Test
    void lancarExcecaoAlunoNaoEncontrado() {
        when(alunoRepository.findById(99L)).thenReturn(Optional.empty());

        Exceptions.ResourceNotFoundException ex = assertThrows(
                Exceptions.ResourceNotFoundException.class,
                () -> alunoService.findById(99L)
        );

        assertEquals("Aluno não encontrado: 99", ex.getMessage());
    }

    @Test
    void listarAlunos() {
        when(alunoRepository.findAll()).thenReturn(List.of(aluno));

        List<Aluno> alunos = alunoService.findAll();

        assertEquals(1, alunos.size());
        assertEquals("Pedro", alunos.get(0).getNome());
        verify(alunoRepository, times(1)).findAll();
    }
}