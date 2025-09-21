package com.infnet.dr1tat.controller;

import com.infnet.dr1tat.model.Disciplina;
import com.infnet.dr1tat.service.DisciplinaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/disciplinas")
public class DisciplinaController {

    @Autowired
    private DisciplinaService disciplinaService;

    @PostMapping
    public ResponseEntity<Disciplina> create(@RequestBody Disciplina disciplina) {
        return ResponseEntity.status(HttpStatus.CREATED).body(disciplinaService.create(disciplina));
    }

    @PutMapping(value = "{id}")
    public ResponseEntity<Disciplina> update(@PathVariable Long id, @RequestBody Disciplina disciplina) {
        disciplina.setId(id);
        return ResponseEntity.ok().body(disciplinaService.update(disciplina));
    }

    @DeleteMapping(value = "{id}")
    public ResponseEntity<Disciplina> delete(@PathVariable Long id) {
        disciplinaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "{id}")
    public ResponseEntity<Disciplina> get(@PathVariable Long id) {
        return ResponseEntity.ok().body(disciplinaService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<Disciplina>> getAll() {
        return ResponseEntity.ok().body(disciplinaService.findAll());
    }
}
