package com.escolinha.futebol.repository;

import com.escolinha.futebol.model.Matricula;
import com.escolinha.futebol.model.enums.StatusMatricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MatriculaRepository extends JpaRepository<Matricula, Long> {


    List<Matricula> findByAlunoId(Long alunoId);


    List<Matricula> findByAlunoIdAndStatus(Long alunoId, StatusMatricula status);


    List<Matricula> findByTurmaId(Long turmaId);

    /**
     * Conta quantas matrículas com um status específico (ex: ATIVA)
     * existem para uma turma.
     * Usaremos isso para verificar se a turma está lotada.
     */
    Long countByTurmaIdAndStatus(Long turmaId, StatusMatricula status);

    /**
     * Verifica se já existe uma matrícula ativa de um aluno
     * específico em uma turma específica.
     * Usaremos para evitar matrículas duplicadas.
     */
    Optional<Matricula> findByAlunoIdAndTurmaIdAndStatus(Long alunoId, Long turmaId, StatusMatricula status);
}