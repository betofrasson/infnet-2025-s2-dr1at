package com.infnet.dr1tat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class NotaRequest {
    private Long alunoId;
    private Long disciplinaId;
    private Double valor;
}
