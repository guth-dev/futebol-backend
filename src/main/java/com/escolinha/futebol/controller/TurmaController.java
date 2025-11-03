package com.escolinha.futebol.controller;

import com.escolinha.futebol.dto.TurmaRequestDTO;
import com.escolinha.futebol.dto.TurmaResponseDTO;
import com.escolinha.futebol.model.Professor;
import com.escolinha.futebol.model.Turma;
import com.escolinha.futebol.service.TurmaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/turmas")
@RequiredArgsConstructor
public class TurmaController {

    private final TurmaService turmaService;

    // --- Mapper (Request DTO -> Entidade) ---
    private Turma convertToEntity(TurmaRequestDTO dto) {
        Turma turma = new Turma();
        turma.setNome(dto.nome());
        turma.setFaixaEtariaMinima(dto.faixaEtariaMinima());
        turma.setFaixaEtariaMaxima(dto.faixaEtariaMaxima());
        turma.setDiaSemana(dto.diaSemana());
        turma.setHorarioInicio(dto.horarioInicio());
        turma.setHorarioFim(dto.horarioFim());
        turma.setLimiteAlunos(dto.limiteAlunos());

        // Cria um objeto Professor "falso" apenas com o ID.
        // O TurmaService já sabe como buscar o professor real a partir disso.
        Professor professor = new Professor();
        professor.setId(dto.professorId());
        turma.setProfessor(professor);

        return turma;
    }

    // --- ENDPOINTS ---

    /**
     * Endpoint: POST /api/turmas
     * Cria uma nova turma.
     */
    @PostMapping
    public ResponseEntity<TurmaResponseDTO> criarTurma(@RequestBody @Valid TurmaRequestDTO turmaDTO) {
        // 1. Converte DTO para Entidade
        Turma turmaParaSalvar = convertToEntity(turmaDTO);

        // 2. Chama o Service (que valida o ID do professor)
        Turma turmaSalva = turmaService.criarTurma(turmaParaSalvar);

        // 3. Converte Entidade para DTO de Resposta
        TurmaResponseDTO respostaDTO = TurmaResponseDTO.fromEntity(turmaSalva);

        // 4. Retorna HTTP 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(respostaDTO);
    }

    /**
     * Endpoint: GET /api/turmas
     * Lista todas as turmas.
     */
    @GetMapping
    public ResponseEntity<List<TurmaResponseDTO>> listarTurmas() {
        List<Turma> turmas = turmaService.listarTodas();

        List<TurmaResponseDTO> respostaDTOs = turmas.stream()
                .map(TurmaResponseDTO::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(respostaDTOs);
    }

    /**
     * Endpoint: GET /api/turmas/{id}
     * Busca uma turma pelo ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TurmaResponseDTO> buscarTurmaPorId(@PathVariable Long id) {
        Turma turma = turmaService.buscarPorId(id);
        return ResponseEntity.ok(TurmaResponseDTO.fromEntity(turma));
    }

    /**
     * Endpoint: DELETE /api/turmas/{id}
     * Deleta uma turma.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarTurma(@PathVariable Long id) {
        turmaService.deletarTurma(id); // Service já tem a regra de negócio
        return ResponseEntity.noContent().build();
    }

    // (Poderíamos implementar o PUT /api/turmas/{id} para atualização,
    // seguindo o mesmo padrão do criarTurma)
}