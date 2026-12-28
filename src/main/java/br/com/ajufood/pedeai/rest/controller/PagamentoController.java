package br.com.ajufood.pedeai.rest.controller;

import br.com.ajufood.pedeai.rest.dto.request.PagamentoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.PagamentoResponseDTO;
import br.com.ajufood.pedeai.service.PagamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pagamento")

public class PagamentoController {

    @Autowired
    private PagamentoService pagamentoService;

    @Operation(summary = "Busca um pagamento pelo ID")
    @GetMapping("/{id}")
    public ResponseEntity<PagamentoResponseDTO> obterPorId(@PathVariable Integer id) {
        PagamentoResponseDTO pagamentoResponseDTO = pagamentoService.obterPorId(id);
        return ResponseEntity.status(HttpStatus.OK).body(pagamentoResponseDTO);
    }

    @Operation(summary = "Lista todos os pagamentos")
    @GetMapping
    public ResponseEntity<List<PagamentoResponseDTO>> obterTodos() {
        List<PagamentoResponseDTO> pagamentoResponseDTOS = pagamentoService.obterTodos();
        return ResponseEntity.ok(pagamentoResponseDTOS);
    }

    @Operation(summary = "Cadastrar um novo pagamento")
    @ApiResponse(responseCode = "201", description = "Pagamento criado com sucesso")
    @PostMapping
    public ResponseEntity<PagamentoResponseDTO> salvar(@Valid @RequestBody PagamentoRequestDTO pagamentoRequestDTO) {
        PagamentoResponseDTO pagamentoNovo = pagamentoService.salvar(pagamentoRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(pagamentoNovo);
    }
    @Operation(summary = "Atualiza um pagamento existente")
    @PutMapping("/{id}")
    public ResponseEntity<PagamentoResponseDTO> atualizar(
            @PathVariable Integer id,
            @RequestBody @Valid PagamentoRequestDTO pagamentoRequestDTO) {
        PagamentoResponseDTO pagamentoAtualizadoDTO = pagamentoService.atualizar(id, pagamentoRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(pagamentoAtualizadoDTO);
    }

    @Operation(summary = "Remove um pagamento pelo id")
    @ApiResponse(responseCode = "204", description = "Pagamento removido com sucesso")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        pagamentoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

}
