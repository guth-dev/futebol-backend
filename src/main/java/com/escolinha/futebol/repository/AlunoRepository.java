package com.escolinha.futebol.repository;

import com.escolinha.futebol.model.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository // Opcional (o JpaRepository já é detectado)
public interface AlunoRepository extends JpaRepository<Aluno, Long> {

}