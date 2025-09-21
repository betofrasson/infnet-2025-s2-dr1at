package com.infnet.dr1tat.controller;

import com.infnet.dr1tat.dto.DisciplinaRequest;
import com.infnet.dr1tat.model.AlunoDisciplina;
import com.infnet.dr1tat.service.AlunoDisciplinaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/matricula")
public class AlunoDisciplinaController {

    @Autowired
    private AlunoDisciplinaService alunoDisciplinaService;

    @PostMapping("/vincular")
    public ResponseEntity<AlunoDisciplina> vincular(@RequestBody DisciplinaRequest request) {
        AlunoDisciplina vinculo = alunoDisciplinaService.vincularAlunoDisciplina(request.getAlunoId(), request.getDisciplinaId());

        return ResponseEntity.status(HttpStatus.CREATED).body(vinculo);
    }

    @PostMapping("/desvincular")
    public ResponseEntity<AlunoDisciplina> desvincular(@RequestBody DisciplinaRequest request) {
        alunoDisciplinaService.desvincularAlunoDisciplina(request.getAlunoId(), request.getDisciplinaId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/disciplina/{disciplinaId}")
    public ResponseEntity<List<AlunoDisciplina>> listarAlunoDisciplina(@PathVariable Long disciplinaId) {
        List<AlunoDisciplina> alunos = alunoDisciplinaService.listarAlunosDaDisciplina(disciplinaId);
        return ResponseEntity.ok().body(alunos);
    }

    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<AlunoDisciplina>> listarDisciplinaAluno(@PathVariable Long alunoId) {
        List<AlunoDisciplina> alunos = alunoDisciplinaService.listarDisciplinasDoAluno(alunoId);
        return ResponseEntity.ok().body(alunos);
    }
}
