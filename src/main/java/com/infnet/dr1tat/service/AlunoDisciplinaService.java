package com.infnet.dr1tat.service;

import com.infnet.dr1tat.exceptions.Exceptions;
import com.infnet.dr1tat.model.Aluno;
import com.infnet.dr1tat.model.AlunoDisciplina;
import com.infnet.dr1tat.model.Disciplina;
import com.infnet.dr1tat.repository.AlunoDisciplinaRepository;
import com.infnet.dr1tat.repository.AlunoRepository;
import com.infnet.dr1tat.repository.DisciplinaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AlunoDisciplinaService {

    @Autowired
    private AlunoDisciplinaRepository alunoDisciplinaRepository;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private AlunoService alunoService;

    @Autowired
    private DisciplinaService disciplinaService;

    @Transactional
    public AlunoDisciplina vincularAlunoDisciplina(Long alunoId, Long disciplinaId) {
        Disciplina disciplina = disciplinaService.findById(disciplinaId);
        Aluno aluno = alunoService.findById(alunoId);

        Optional<AlunoDisciplina> localizado = alunoDisciplinaRepository
                .findByAlunoIdAndDisciplinaId(alunoId, disciplinaId)
                .stream().findFirst();
        if (localizado.isPresent()) return localizado.get();

        var alunoDisciplina = new AlunoDisciplina();
        alunoDisciplina.setAluno(aluno);
        alunoDisciplina.setDisciplina(disciplina);
        return alunoDisciplinaRepository.save(alunoDisciplina);
    }

    @Transactional
    public void desvincularAlunoDisciplina(Long alunoId, Long disciplinaId) {
        alunoDisciplinaRepository.findByAlunoIdAndDisciplinaId(alunoId, disciplinaId)
                .ifPresent(alunoDisciplinaRepository::delete);
    }

    public List<AlunoDisciplina> listarAlunosDaDisciplina(Long disciplinaId) {
        disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new Exceptions.NotFoundException("Disciplina não encontrada: " + disciplinaId));
        return alunoDisciplinaRepository.findByDisciplinaId(disciplinaId);
    }

    public List<AlunoDisciplina> listarDisciplinasDoAluno(Long alunoId) {
        alunoRepository.findById(alunoId)
                .orElseThrow(() -> new Exceptions.NotFoundException("Aluno não encontrado: " + alunoId));
        return alunoDisciplinaRepository.findByAlunoId(alunoId);
    }
}
