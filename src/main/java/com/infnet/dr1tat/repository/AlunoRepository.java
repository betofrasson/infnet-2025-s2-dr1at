package com.infnet.dr1tat.repository;

import com.infnet.dr1tat.model.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {
}
