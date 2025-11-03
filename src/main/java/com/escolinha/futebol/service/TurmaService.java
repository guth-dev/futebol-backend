package com.escolinha.futebol.service;

import com.escolinha.futebol.model.Professor;
import com.escolinha.futebol.model.Turma;
import com.escolinha.futebol.repository.ProfessorRepository;
import com.escolinha.futebol.repository.TurmaRepository;
import com.escolinha.futebol.service.exceptions.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TurmaService {

    private final TurmaRepository turmaRepository;
    // O TurmaService também precisa saber sobre Professores
    private final ProfessorRepository professorRepository;

    // Podemos injetar o ProfessorService se preferirmos,
    // mas para buscar o Professor, o Repository é suficiente.

    /**
     * Cria uma nova turma.
     * REGRA: O ID do professor associado deve existir.
     */
    @Transactional
    public Turma criarTurma(Turma turma) {
        // 1. Verifica se o Professor enviado na Turma existe
        Long idProfessor = turma.getProfessor().getId();
        if (idProfessor == null) {
            throw new RegraNegocioException("A turma deve ser associada a um professor.");
        }

        Professor professor = professorRepository.findById(idProfessor)
                .orElseThrow(() -> new RegraNegocioException("Professor com ID " + idProfessor + " não encontrado."));

        // 2. Garante que a turma está associada ao objeto Professor completo
        turma.setProfessor(professor);

        // TODO: Adicionar regra de faixa etária (Minima < Maxima)

        return turmaRepository.save(turma);
    }

    @Transactional(readOnly = true)
    public List<Turma> listarTodas() {
        return turmaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Turma buscarPorId(Long id) {
        return turmaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Turma não encontrada com o ID: " + id));
    }

    // Métodos de 'atualizar' e 'deletar' seguiriam o mesmo padrão...
    // Na deleção, teríamos que verificar se a turma possui matrículas

    /**
     * Deleta uma turma.
     * REGRA: Não permite deletar se houver matrículas (alunos) associadas.
     */
    @Transactional
    public void deletarTurma(Long id) {
        Turma turma = buscarPorId(id); // Valida se a turma existe

        // Verifica a lista de matrículas mapeada na entidade Turma
        if (turma.getMatriculas() != null && !turma.getMatriculas().isEmpty()) {

            // Verificação extra: só impede se houver matrículas ATIVAS
            boolean temAtivas = turma.getMatriculas().stream()
                    .anyMatch(m -> m.getStatus() == com.escolinha.futebol.model.enums.StatusMatricula.ATIVA);

            if (temAtivas) {
                throw new RegraNegocioException("Não é possível excluir a turma, pois ela possui alunos com matrícula ativa.");
            }
        }

        turmaRepository.deleteById(id);
    }
}