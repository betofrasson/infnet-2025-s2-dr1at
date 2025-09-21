package com.infnet.dr1tat.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "aluno_disciplina")
public class AlunoDisciplina implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "disciplina_id", nullable = false, foreignKey = @ForeignKey(name = "fk_aludisc_disciplina"))
    private Disciplina disciplina;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aluno_id", nullable = false, foreignKey = @ForeignKey(name = "fk_aludisc_aluno"))
    private Aluno aluno;

    @OneToMany(mappedBy = "alunoDisciplina", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private Set<Nota> notas = new HashSet<>();
}
