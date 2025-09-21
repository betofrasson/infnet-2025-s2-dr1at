package com.infnet.dr1tat.service;

import com.infnet.dr1tat.exceptions.Exceptions;
import com.infnet.dr1tat.model.Aluno;
import com.infnet.dr1tat.model.AlunoDisciplina;
import com.infnet.dr1tat.model.Disciplina;
import com.infnet.dr1tat.model.Nota;
import com.infnet.dr1tat.repository.AlunoDisciplinaRepository;
import com.infnet.dr1tat.repository.NotaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

class NotaServiceTest {

    @Mock
    private NotaRepository notaRepository;

    @Mock
    private AlunoDisciplinaRepository alunoDisciplinaRepository;

    @InjectMocks
    private NotaService notaService;

    private Aluno aluno;
    private Disciplina disciplina;
    private AlunoDisciplina alunoDisciplina;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        aluno = new Aluno();
        aluno.setId(1L);
        aluno.setId(1L);
        aluno.setNome("Pedro");
        aluno.setCpf("12345678901");
        aluno.setTelefone("48999991122");
        aluno.setEmail("pedro@gmail.com");
        aluno.setEndereco("Av. Central, 123");

        disciplina = new Disciplina();
        disciplina.setId(1L);
        disciplina.setCodigo("MT");
        disciplina.setNome("Matemática");

        alunoDisciplina = new AlunoDisciplina();
        alunoDisciplina.setAluno(aluno);
        alunoDisciplina.setDisciplina(disciplina);
    }

    @Test
    void atribuirNotaExcecaoQuandoValorNullOuForaDoIntervalo() {
        // null
        var ex1 = assertThrows(Exceptions.GenericException.class,
                () -> notaService.atribuirNota(10L, 20L, null));
        assertTrue(ex1.getMessage().contains("entre 0.0 e 10.0"));

        // < 0
        var ex2 = assertThrows(Exceptions.GenericException.class,
                () -> notaService.atribuirNota(10L, 20L, -1.0));
        assertTrue(ex2.getMessage().contains("entre 0.0 e 10.0"));

        // > 10
        var ex3 = assertThrows(Exceptions.GenericException.class,
                () -> notaService.atribuirNota(10L, 20L, 10.1));
        assertTrue(ex3.getMessage().contains("entre 0.0 e 10.0"));

        // Não deve chamar repositórios nesses casos
        verifyNoInteractions(alunoDisciplinaRepository, notaRepository);
    }

    @Test
    void atribuirNotaExcecaoQuandoAlunoNaoMatriculadoNaDisciplina() {
        when(alunoDisciplinaRepository.findByAlunoIdAndDisciplinaId(10L, 20L))
                .thenReturn(Optional.empty());

        var ex = assertThrows(Exceptions.GenericException.class,
                () -> notaService.atribuirNota(10L, 20L, 8.0));

        assertTrue(ex.getMessage().contains("não está matriculado"));
        verify(alunoDisciplinaRepository).findByAlunoIdAndDisciplinaId(10L, 20L);
        verifyNoInteractions(notaRepository);
    }

    @Test
    void atribuirNotaSucesso() {
        when(alunoDisciplinaRepository.findByAlunoIdAndDisciplinaId(10L, 20L))
                .thenReturn(Optional.of(alunoDisciplina));

        Nota salvo = new Nota();
        salvo.setId(99L);
        salvo.setAlunoDisciplina(alunoDisciplina);
        salvo.setValor(9.0);

        when(notaRepository.save(any(Nota.class))).thenReturn(salvo);

        var resultado = notaService.atribuirNota(10L, 20L, 9.0);

        assertNotNull(resultado);
        assertEquals(99L, resultado.getId());
        assertEquals(9.0, resultado.getValor());
        assertEquals(aluno.getId(), resultado.getAlunoDisciplina().getAluno().getId());
        assertEquals(disciplina.getId(), resultado.getAlunoDisciplina().getDisciplina().getId());

        verify(alunoDisciplinaRepository).findByAlunoIdAndDisciplinaId(10L, 20L);
        verify(notaRepository).save(any(Nota.class));
    }

    @Test
    void listarAprovados() {
        Object[] row = new Object[] { aluno, disciplina, 7.5 };
        when(notaRepository.findAprovadosByDisciplina(20L)).thenReturn(List.<Object[]>of(row));

        var dtos = notaService.listarAprovados(20L);

        assertEquals(1, dtos.size());
        var dto = dtos.get(0);

        assertEquals(aluno.getId(), dto.getAlunoId());
        assertEquals(aluno.getNome(), dto.getAlunoNome());
        assertEquals(disciplina.getCodigo(), dto.getDisciplinaCodigo());
        assertEquals(disciplina.getNome(), dto.getDisciplinaNome());
        assertEquals(7.5, dto.getMedia());
        verify(notaRepository).findAprovadosByDisciplina(20L);
    }

    @Test
    void listarReprovados() {
        Object[] row = new Object[] { aluno, disciplina, 3.0 };
        when(notaRepository.findReprovadosByDisciplina(20L)).thenReturn(List.<Object[]>of(row));

        var dtos = notaService.listarReprovados(20L);

        assertEquals(1, dtos.size());
        var dto = dtos.get(0);

        assertEquals(aluno.getId(), dto.getAlunoId());
        assertEquals(aluno.getNome(), dto.getAlunoNome());
        assertEquals(disciplina.getCodigo(), dto.getDisciplinaCodigo());
        assertEquals(disciplina.getNome(), dto.getDisciplinaNome());
        assertEquals(3.0, dto.getMedia());
        verify(notaRepository).findReprovadosByDisciplina(20L);
    }

    @Test
    void listarAprovadosReprovadosVazios() {
        when(notaRepository.findAprovadosByDisciplina(20L)).thenReturn(List.of());
        when(notaRepository.findReprovadosByDisciplina(20L)).thenReturn(List.of());

        assertTrue(notaService.listarAprovados(20L).isEmpty());
        assertTrue(notaService.listarReprovados(20L).isEmpty());
    }
}