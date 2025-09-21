package com.infnet.dr1tat.service;

import com.infnet.dr1tat.exceptions.Exceptions;
import com.infnet.dr1tat.model.Aluno;
import com.infnet.dr1tat.repository.AlunoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AlunoService {

    @Autowired
    private AlunoRepository alunoRepository;

    public Aluno create(Aluno aluno) {
        return alunoRepository.save(aluno);
    }

    public Aluno update(Aluno aluno) {
        Optional<Aluno> localizado = alunoRepository.findById(aluno.getId());
        UpdatedAluno(localizado, aluno);
        return alunoRepository.save(localizado.get());
    }

    private void UpdatedAluno(Optional<Aluno> localizado, Aluno aluno) {
        localizado.get().setNome(aluno.getNome());
        localizado.get().setCpf(aluno.getCpf());
        localizado.get().setTelefone(aluno.getTelefone());
        localizado.get().setEmail(aluno.getEmail());
        localizado.get().setEndereco(aluno.getEndereco());
    }

    public void delete(Long id) {
        alunoRepository.deleteById(id);
    }

    public Aluno findById(Long id) {
        return alunoRepository.findById(id)
                .orElseThrow(() -> new Exceptions.ResourceNotFoundException("Aluno não encontrado: " + id));
    }

    public List<Aluno> findAll() {
        return alunoRepository.findAll();
    }
}
