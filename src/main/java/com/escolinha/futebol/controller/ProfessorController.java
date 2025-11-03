package com.escolinha.futebol.controller;

import com.escolinha.futebol.dto.ProfessorRequestDTO;
import com.escolinha.futebol.dto.ProfessorResponseDTO;
import com.escolinha.futebol.model.Professor;
import com.escolinha.futebol.service.ProfessorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/professores") // URL base para professores
@RequiredArgsConstructor
public class ProfessorController {

    private final ProfessorService professorService;

    // --- Mapper (Request DTO -> Entidade) ---
    private Professor convertToEntity(ProfessorRequestDTO dto) {
        Professor professor = new Professor();
        professor.setNome(dto.nome());
        professor.setCpf(dto.cpf());

        // Data de contratação é gerenciada pelo servidor (regra de negócio)
        if (professor.getId() == null) { // Apenas se for um novo professor
            professor.setDataContratacao(LocalDate.now());
        }
        return professor;
    }

    // --- ENDPOINTS ---

    /**
     * Endpoint: POST /api/professores
     * Cria um novo professor.
     */
    @PostMapping
    public ResponseEntity<ProfessorResponseDTO> criarProfessor(@RequestBody @Valid ProfessorRequestDTO professorDTO) {
        // 1. Converte DTO para Entidade
        Professor professorParaSalvar = convertToEntity(professorDTO);

        // 2. Chama o Service (que valida o CPF duplicado)
        Professor professorSalvo = professorService.criarProfessor(professorParaSalvar);

        // 3. Converte Entidade para DTO de Resposta
        ProfessorResponseDTO respostaDTO = ProfessorResponseDTO.fromEntity(professorSalvo);

        // 4. Retorna HTTP 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(respostaDTO);
    }

    /**
     * Endpoint: GET /api/professores
     * Lista todos os professores.
     */
    @GetMapping
    public ResponseEntity<List<ProfessorResponseDTO>> listarProfessores() {
        List<Professor> professores = professorService.listarTodos();

        List<ProfessorResponseDTO> respostaDTOs = professores.stream()
                .map(ProfessorResponseDTO::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(respostaDTOs);
    }

    /**
     * Endpoint: GET /api/professores/{id}
     * Busca um professor pelo ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProfessorResponseDTO> buscarProfessorPorId(@PathVariable Long id) {
        Professor professor = professorService.buscarPorId(id);
        return ResponseEntity.ok(ProfessorResponseDTO.fromEntity(professor));
    }

    /**
     * Endpoint: PUT /api/professores/{id}
     * Atualiza um professor.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProfessorResponseDTO> atualizarProfessor(@PathVariable Long id, @RequestBody @Valid ProfessorRequestDTO professorDTO) {
        // 1. Converte DTO para Entidade (Apenas os campos que podem ser atualizados)
        Professor professorParaAtualizar = new Professor();
        professorParaAtualizar.setNome(professorDTO.nome());
        // Não passamos o CPF, pois o service não deve atualizá-lo

        // 2. Chama o Service
        Professor professorAtualizado = professorService.atualizarProfessor(id, professorParaAtualizar);

        // 3. Converte e retorna
        return ResponseEntity.ok(ProfessorResponseDTO.fromEntity(professorAtualizado));
    }

    /**
     * Endpoint: DELETE /api/professores/{id}
     * Deleta um professor.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarProfessor(@PathVariable Long id) {
        // O Service já tem a regra que impede deletar professor com turmas
        professorService.deletarProfessor(id);

        // Retorna HTTP 204 No Content
        return ResponseEntity.noContent().build();
    }
}