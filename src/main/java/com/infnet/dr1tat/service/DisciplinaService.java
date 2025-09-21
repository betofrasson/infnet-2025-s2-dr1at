package com.infnet.dr1tat.service;

import com.infnet.dr1tat.exceptions.Exceptions;
import com.infnet.dr1tat.model.Disciplina;
import com.infnet.dr1tat.repository.DisciplinaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DisciplinaService {

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    public Disciplina create(Disciplina disciplina) {
        return disciplinaRepository.save(disciplina);
    }

    public Disciplina update(Disciplina disciplina) {
        Optional<Disciplina> localizado = disciplinaRepository.findById(disciplina.getId());
        UpdatedDisciplina(localizado, disciplina);
        return disciplinaRepository.save(localizado.get());
    }

    private void UpdatedDisciplina(Optional<Disciplina> localizado, Disciplina disciplina) {
        localizado.get().setCodigo(disciplina.getCodigo());
        localizado.get().setNome(disciplina.getNome());
    }

    public void delete(Long id) {
        disciplinaRepository.deleteById(id);
    }

    public Disciplina findById(Long id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new Exceptions.ResourceNotFoundException("Disciplina não encontrada: " + id));
    }

    public List<Disciplina> findAll() {
        return disciplinaRepository.findAll();
    }
}
