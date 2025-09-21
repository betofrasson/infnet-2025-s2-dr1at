package com.infnet.dr1tat.service;

import com.infnet.dr1tat.dto.AlunoMediaDTO;
import com.infnet.dr1tat.exceptions.Exceptions;
import com.infnet.dr1tat.model.Aluno;
import com.infnet.dr1tat.model.AlunoDisciplina;
import com.infnet.dr1tat.model.Disciplina;
import com.infnet.dr1tat.model.Nota;
import com.infnet.dr1tat.repository.AlunoDisciplinaRepository;
import com.infnet.dr1tat.repository.NotaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotaService {

    @Autowired
    private NotaRepository notaRepository;

    @Autowired
    private AlunoDisciplinaRepository alunoDisciplinaRepository;

    @Transactional
    public Nota atribuirNota(Long alunoId, Long disciplinaId, Double valor) {
        if (valor == null || valor < 0 || valor > 10) {
            throw new Exceptions.GenericException("Valor da nota deve estar entre 0.0 e 10.0");
        }


        AlunoDisciplina matricula = alunoDisciplinaRepository
                .findByAlunoIdAndDisciplinaId(alunoId, disciplinaId)
                .stream().findFirst()
                .orElseThrow(() -> new Exceptions.GenericException("Aluno não está matriculado nessa disciplina."));

        Nota nota = new Nota();
        nota.setAlunoDisciplina(matricula);
        nota.setValor(valor);
        return notaRepository.save(nota);
    }

    public List<AlunoMediaDTO> listarAprovados(Long disciplinaId) {
        return notaRepository.findAprovadosByDisciplina(disciplinaId).stream()
                .map(obj -> {
                    Aluno aluno = (Aluno) obj[0];
                    Disciplina disciplina = (Disciplina) obj[1];
                    Double media = (Double) obj[2];
                    return new AlunoMediaDTO(aluno.getId(), aluno.getNome(), disciplina.getCodigo(), disciplina.getNome(), media);
                })
                .toList();
    }

    public List<AlunoMediaDTO> listarReprovados(Long disciplinaId) {
        return notaRepository.findReprovadosByDisciplina(disciplinaId).stream()
                .map(obj -> {
                    Aluno aluno = (Aluno) obj[0];
                    Disciplina disciplina = (Disciplina) obj[1];
                    Double media = (Double) obj[2];
                    return new AlunoMediaDTO(aluno.getId(), aluno.getNome(), disciplina.getCodigo(), disciplina.getNome(), media);
                })
                .toList();
    }
}
