package com.infnet.dr1tat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class AlunoMediaDTO {
    private Long alunoId;
    private String alunoNome;
    private String disciplinaCodigo;
    private String disciplinaNome;
    private Double media;
}
