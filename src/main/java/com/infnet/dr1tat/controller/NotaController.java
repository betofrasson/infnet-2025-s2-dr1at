package com.infnet.dr1tat.controller;

import com.infnet.dr1tat.dto.AlunoMediaDTO;
import com.infnet.dr1tat.dto.NotaRequest;
import com.infnet.dr1tat.model.Nota;
import com.infnet.dr1tat.service.NotaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notas")
public class NotaController {

    @Autowired
    private NotaService notaService;

    @PostMapping("/atribuir")
    public ResponseEntity<Nota> atribuir_nota(@RequestBody NotaRequest request) {
        Nota nota = notaService.atribuirNota(request.getAlunoId(), request.getDisciplinaId(), request.getValor());

        return ResponseEntity.status(HttpStatus.CREATED).body(nota);
    }

    @GetMapping("/aprovados/{disciplinaId}")
    public ResponseEntity<List<AlunoMediaDTO>> listarAprovados(@PathVariable Long disciplinaId) {
        return ResponseEntity.ok(notaService.listarAprovados(disciplinaId));
    }

    @GetMapping("/reprovados/{disciplinaId}")
    public ResponseEntity<List<AlunoMediaDTO>> listarReprovados(@PathVariable Long disciplinaId) {
        return ResponseEntity.ok(notaService.listarReprovados(disciplinaId));
    }
}
