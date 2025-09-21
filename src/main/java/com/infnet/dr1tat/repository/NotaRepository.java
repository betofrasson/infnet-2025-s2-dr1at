package com.infnet.dr1tat.repository;

import com.infnet.dr1tat.model.Nota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotaRepository extends JpaRepository<Nota, Long> {
    @Query("""
        SELECT n.alunoDisciplina.aluno, n.alunoDisciplina.disciplina, AVG(n.valor)
        FROM Nota n
        WHERE n.alunoDisciplina.disciplina.id = :disciplinaId
        GROUP BY n.alunoDisciplina.aluno, n.alunoDisciplina.disciplina
        HAVING AVG(n.valor) >= 7
    """)
    List<Object[]> findAprovadosByDisciplina(@Param("disciplinaId") Long disciplinaId);

    @Query("""
        SELECT n.alunoDisciplina.aluno, n.alunoDisciplina.disciplina, AVG(n.valor)
        FROM Nota n
        WHERE n.alunoDisciplina.disciplina.id = :disciplinaId
        GROUP BY n.alunoDisciplina.aluno, n.alunoDisciplina.disciplina
        HAVING AVG(n.valor) < 7
    """)
    List<Object[]> findReprovadosByDisciplina(@Param("disciplinaId") Long disciplinaId);
}
