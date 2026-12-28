package br.com.ajufood.pedeai.rest.controller;


import br.com.ajufood.pedeai.rest.dto.request.EnderecoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.EnderecoResponseDTO;
import br.com.ajufood.pedeai.service.EnderecoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.List;

@RestController
@RequestMapping("/endereco")
public class EnderecoController {

    @Autowired
    private EnderecoService enderecoService;

    @Operation(summary = "Busca um endereço pelo id")
    @GetMapping("/{id}")
    public ResponseEntity<EnderecoResponseDTO> obterPorId(@PathVariable Integer id) {
        EnderecoResponseDTO enderecoResponseDTO = enderecoService.obterPorId(id);
        return ResponseEntity.status(HttpStatus.OK).body(enderecoResponseDTO);
    }

    @Operation(summary = "Lista todos os endereços")
    @GetMapping
    public ResponseEntity<List<EnderecoResponseDTO>> obterTodos() {
        List<EnderecoResponseDTO> enderecoResponseDTO = enderecoService.obterTodos();
        return ResponseEntity.ok(enderecoResponseDTO);
    }

    @Operation(summary = "Cadastra um novo endereço")
    @ApiResponse(responseCode = "201", description = "Endereço criado com sucesso")
    @PostMapping
    public ResponseEntity<EnderecoResponseDTO> salvar(@Valid @RequestBody EnderecoRequestDTO enderecoRequestDTO) {
        EnderecoResponseDTO enderecoNovo = enderecoService.salvar(enderecoRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(enderecoNovo);
    }

    @Operation(summary = "Atualiza um endereço existente")
    @PutMapping("/{id}")
    public ResponseEntity<EnderecoResponseDTO> atualizar(
            @PathVariable Integer id,
            @RequestBody @Valid EnderecoRequestDTO enderecoRequestDTO) {
        EnderecoResponseDTO enderecoAtualizadoDTO = enderecoService.atualizar(id, enderecoRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(enderecoAtualizadoDTO);
    }

    @Operation(summary = "Remove um endereço pelo id")
    @ApiResponse(responseCode = "204", description = "Endereço removido com sucesso")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        enderecoService.deletar(id);
        return ResponseEntity.noContent().build();
    }


}
