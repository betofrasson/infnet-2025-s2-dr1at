package com.infnet.dr1tat.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "nota")
public class Nota implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "alunodisc_id", nullable = false, foreignKey = @ForeignKey(name = "fk_nota_alunodisc"))
    @JsonBackReference
    private AlunoDisciplina alunoDisciplina;

    @Column(nullable = false)
    private Double valor;
}
