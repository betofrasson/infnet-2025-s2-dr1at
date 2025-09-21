package com.infnet.dr1tat.controller;

import com.infnet.dr1tat.model.Aluno;
import com.infnet.dr1tat.service.AlunoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/alunos")
public class AlunoController {

    @Autowired
    private AlunoService alunoService;

    @PostMapping
    public ResponseEntity<Aluno> create(@RequestBody Aluno aluno) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alunoService.create(aluno));
    }

    @PutMapping(value = "{id}")
    public ResponseEntity<Aluno> update(@PathVariable Long id, @RequestBody Aluno aluno) {
        aluno.setId(id);
        return ResponseEntity.ok().body(alunoService.update(aluno));
    }

    @DeleteMapping(value = "{id}")
    public ResponseEntity<Aluno> delete(@PathVariable Long id) {
        alunoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "{id}")
    public ResponseEntity<Aluno> get(@PathVariable Long id) {
        return ResponseEntity.ok().body(alunoService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<Aluno>> getAll() {
        return ResponseEntity.ok().body(alunoService.findAll());
    }

}
