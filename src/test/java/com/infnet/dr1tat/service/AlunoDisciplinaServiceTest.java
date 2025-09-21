package com.infnet.dr1tat.service;

import com.infnet.dr1tat.exceptions.Exceptions;
import com.infnet.dr1tat.model.Aluno;
import com.infnet.dr1tat.model.AlunoDisciplina;
import com.infnet.dr1tat.model.Disciplina;
import com.infnet.dr1tat.repository.AlunoDisciplinaRepository;
import com.infnet.dr1tat.repository.AlunoRepository;
import com.infnet.dr1tat.repository.DisciplinaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

class AlunoDisciplinaServiceTest {

    @InjectMocks
    private AlunoDisciplinaService service;

    @Mock
    private AlunoDisciplinaRepository alunoDisciplinaRepository;

    @Mock
    private AlunoService alunoService;

    @Mock
    private DisciplinaService disciplinaService;

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private DisciplinaRepository disciplinaRepository;

    private Aluno aluno;
    private Disciplina disciplina;
    private AlunoDisciplina alunoDisciplina;

    @BeforeEach
    void setup() {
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
    void vincularAlunoDisciplina() {
        when(alunoService.findById(1L)).thenReturn(aluno);
        when(disciplinaService.findById(1L)).thenReturn(disciplina);
        when(alunoDisciplinaRepository.findByAlunoIdAndDisciplinaId(1L, 1L))
                .thenReturn(Optional.empty());
        when(alunoDisciplinaRepository.save(any(AlunoDisciplina.class)))
                .thenReturn(alunoDisciplina);

        AlunoDisciplina resultado = service.vincularAlunoDisciplina(1L, 1L);

        assertNotNull(resultado);
        assertEquals(aluno.getId(), resultado.getAluno().getId());
        assertEquals(disciplina.getId(), resultado.getDisciplina().getId());
        verify(alunoDisciplinaRepository, times(1)).save(any(AlunoDisciplina.class));
    }

    @Test
    void desvincularAlunoDisciplina() {
        when(alunoDisciplinaRepository.findByAlunoIdAndDisciplinaId(1L, 1L))
                .thenReturn(Optional.of(alunoDisciplina));

        service.desvincularAlunoDisciplina(1L, 1L);

        verify(alunoDisciplinaRepository, times(1)).delete(alunoDisciplina);
    }

    @Test
    void lancarExceptionDisciplinaNaoExistir() {
        when(disciplinaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(Exceptions.NotFoundException.class,
                () -> service.listarAlunosDaDisciplina(1L));
    }

    @Test
    void listarAlunosDaDisciplina() {
        when(disciplinaRepository.findById(1L)).thenReturn(Optional.of(disciplina));
        when(alunoDisciplinaRepository.findByDisciplinaId(1L))
                .thenReturn(List.of(alunoDisciplina));

        var resultado = service.listarAlunosDaDisciplina(1L);

        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
        assertEquals(alunoDisciplina, resultado.get(0));
    }

    @Test
    void lancarExceptionAlunoNaoExistir() {
        when(alunoRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(Exceptions.NotFoundException.class,
                () -> service.listarDisciplinasDoAluno(1L));
    }

    @Test
    void listarDisciplinasDoAluno() {
        when(alunoRepository.findById(1L)).thenReturn(Optional.of(aluno));
        when(alunoDisciplinaRepository.findByAlunoId(1L))
                .thenReturn(List.of(alunoDisciplina));

        List<AlunoDisciplina> resultado = service.listarDisciplinasDoAluno(1L);

        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
        assertEquals(alunoDisciplina, resultado.get(0));
    }
}