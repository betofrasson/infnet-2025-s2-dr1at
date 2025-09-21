package com.infnet.dr1tat.service;

import com.infnet.dr1tat.exceptions.Exceptions;
import com.infnet.dr1tat.model.Disciplina;
import com.infnet.dr1tat.repository.DisciplinaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

class DisciplinaServiceTest {

    @Mock
    private DisciplinaRepository disciplinaRepository;

    @InjectMocks
    private DisciplinaService disciplinaService;

    private Disciplina disciplina;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        disciplina = new Disciplina();
        disciplina.setId(1L);
        disciplina.setCodigo("MT");
        disciplina.setNome("Matemática");
    }

    @Test
    void cadastrarDisciplina() {
        when(disciplinaRepository.save(disciplina)).thenReturn(disciplina);

        Disciplina salva = disciplinaService.create(disciplina);

        assertNotNull(salva);
        assertEquals("Matemática", salva.getNome());
        verify(disciplinaRepository, times(1)).save(disciplina);
    }

    @Test
    void alterarDisciplina() {
        Disciplina nova = new Disciplina();
        nova.setId(1L);
        nova.setCodigo("MT2");
        nova.setNome("Matemática Avançada");

        when(disciplinaRepository.findById(1L)).thenReturn(Optional.of(disciplina));
        when(disciplinaRepository.save(any(Disciplina.class))).thenAnswer(inv -> inv.getArgument(0));

        Disciplina result = disciplinaService.update(nova);

        assertEquals("MT2", result.getCodigo());
        assertEquals("Matemática Avançada", result.getNome());
        verify(disciplinaRepository).findById(1L);
        verify(disciplinaRepository).save(any(Disciplina.class));
    }

    @Test
    void removerDisciplina() {
        doNothing().when(disciplinaRepository).deleteById(1L);

        disciplinaService.delete(1L);

        verify(disciplinaRepository, times(1)).deleteById(1L);
    }

    @Test
    void lancarExcecaoDisciplinaNaoEncontrada() {
        when(disciplinaRepository.findById(99L)).thenReturn(Optional.empty());

        Exceptions.ResourceNotFoundException ex = assertThrows(
                Exceptions.ResourceNotFoundException.class,
                () -> disciplinaService.findById(99L)
        );

        assertEquals("Disciplina não encontrada: 99", ex.getMessage());
    }

    @Test
    void listarDisciplinas() {
        when(disciplinaRepository.findAll()).thenReturn(List.of(disciplina));

        List<Disciplina> disciplinas = disciplinaService.findAll();

        assertEquals(1, disciplinas.size());
        assertEquals("Matemática", disciplinas.get(0).getNome());
        verify(disciplinaRepository, times(1)).findAll();
    }
}