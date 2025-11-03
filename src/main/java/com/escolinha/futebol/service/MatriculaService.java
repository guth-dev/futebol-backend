package com.escolinha.futebol.service;

import com.escolinha.futebol.model.Aluno;
import com.escolinha.futebol.model.Matricula;
import com.escolinha.futebol.model.Turma;
import com.escolinha.futebol.model.enums.StatusMatricula;
import com.escolinha.futebol.repository.MatriculaRepository;
import com.escolinha.futebol.service.exceptions.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import java.time.LocalDate;
import java.time.Period; // Importar Period

@Service
@RequiredArgsConstructor
public class MatriculaService {

    // Injetamos os outros serviços e o repositório de matrícula
    private final MatriculaRepository matriculaRepository;
    private final AlunoService alunoService;
    private final TurmaService turmaService;

    /**
     * Método principal para criar uma nova matrícula.
     * Implementa todas as regras de negócio.
     */
    @Transactional
    public Matricula realizarMatricula(Long alunoId, Long turmaId) {

        // --- VALIDAÇÃO 1: O Aluno e a Turma existem? ---
        // (Reaproveitamos a lógica dos outros serviços)
        Aluno aluno = alunoService.buscarPorId(alunoId);
        Turma turma = turmaService.buscarPorId(turmaId);

        // --- REGRA 1: O Aluno está ativo? ---
        if (!aluno.getAtivo()) {
            throw new RegraNegocioException("O aluno " + aluno.getNome() + " está inativo e não pode ser matriculado.");
        }

        // --- REGRA 2: O Aluno já está matriculado nesta turma? ---
        // (Usamos o novo método do repositório)
        Optional<Matricula> matriculaExistente = matriculaRepository.findByAlunoIdAndTurmaIdAndStatus(
                alunoId, turmaId, StatusMatricula.ATIVA
        );
        if (matriculaExistente.isPresent()) {
            throw new RegraNegocioException("O aluno já possui uma matrícula ativa nesta turma.");
        }

        // --- REGRA 3: A Turma tem vagas? ---
        if (turma.getLimiteAlunos() != null && turma.getLimiteAlunos() > 0) {
            // (Usamos o novo método de contagem)
            Long matriculasAtivasNaTurma = matriculaRepository.countByTurmaIdAndStatus(turmaId, StatusMatricula.ATIVA);

            if (matriculasAtivasNaTurma >= turma.getLimiteAlunos()) {
                throw new RegraNegocioException("A turma " + turma.getNome() + " está lotada.");
            }
        }

        // --- REGRA 4: O Aluno atende à faixa etária da turma? ---
        int idadeAluno = Period.between(aluno.getDataNascimento(), LocalDate.now()).getYears();

        if (turma.getFaixaEtariaMinima() != null && idadeAluno < turma.getFaixaEtariaMinima()) {
            throw new RegraNegocioException("O aluno (idade " + idadeAluno + ") não atende a idade mínima da turma (" + turma.getFaixaEtariaMinima() + ").");
        }
        if (turma.getFaixaEtariaMaxima() != null && idadeAluno > turma.getFaixaEtariaMaxima()) {
            throw new RegraNegocioException("O aluno (idade " + idadeAluno + ") excede a idade máxima da turma (" + turma.getFaixaEtariaMaxima() + ").");
        }

        // --- SUCESSO: Todas as regras passaram ---
        Matricula novaMatricula = new Matricula();
        novaMatricula.setAluno(aluno);
        novaMatricula.setTurma(turma);
        novaMatricula.setDataMatricula(LocalDate.now());
        novaMatricula.setStatus(StatusMatricula.ATIVA);

        return matriculaRepository.save(novaMatricula);
    }

    /**
     * Altera o status de uma matrícula para TRANCADA.
     */
    @Transactional
    public Matricula trancarMatricula(Long matriculaId) {
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new RegraNegocioException("Matrícula não encontrada com o ID: " + matriculaId));

        matricula.setStatus(StatusMatricula.TRANCADA);
        return matriculaRepository.save(matricula);
    }

    @Transactional(readOnly = true)
    public List<Matricula> listarTodas() {
        return matriculaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Matricula> listarPorAluno(Long alunoId) {
        // Valida se o aluno existe
        alunoService.buscarPorId(alunoId);
        return matriculaRepository.findByAlunoId(alunoId);
    }

    @Transactional(readOnly = true)
    public List<Matricula> listarPorTurma(Long turmaId) {
        // Valida se a turma existe
        turmaService.buscarPorId(turmaId);
        return matriculaRepository.findByTurmaId(turmaId);
    }
}