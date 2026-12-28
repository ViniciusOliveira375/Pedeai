package br.com.ajufood.pedeai.rest.controller;


import br.com.ajufood.pedeai.rest.dto.request.FormaPagamentoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.FormaPagamentoResponseDTO;
import br.com.ajufood.pedeai.service.FormaPagamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/formaPagamento")
public class FormaPagamentoController {

    @Autowired
    private FormaPagamentoService formaPagamentoService;

    @Operation(summary = "Busca uma forma de pagamento pelo id")
    @GetMapping("/{id}")
    public ResponseEntity<FormaPagamentoResponseDTO> obterPorId(@PathVariable Integer id) {
        FormaPagamentoResponseDTO formaPagamentoResponseDTO = formaPagamentoService.obterPorId(id);
        return ResponseEntity.status(HttpStatus.OK).body(formaPagamentoResponseDTO);
    }

    @Operation(summary = "Lista todas as formas de pagamento")
    @GetMapping
    public ResponseEntity<List<FormaPagamentoResponseDTO>> obterTodos() {
        List<FormaPagamentoResponseDTO> formaPagamentoResponseDTOS = formaPagamentoService.obterTodos();
        return ResponseEntity.ok(formaPagamentoResponseDTOS);
    }

    @Operation(summary = "Cadastra uma nova forma de pagamento")
    @ApiResponse(responseCode = "201", description = "Forma de pagamento criada com sucesso")
    @PostMapping
    public ResponseEntity<FormaPagamentoResponseDTO> salvar(@Valid @RequestBody FormaPagamentoRequestDTO formaPagamentoRequestDTO) {
        FormaPagamentoResponseDTO formaPagamentoNova = formaPagamentoService.salvar(formaPagamentoRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(formaPagamentoNova);
    }

    @Operation(summary = "Atualiza uma forma de pagamento existente")
    @PutMapping("/{id}")
    public ResponseEntity<FormaPagamentoResponseDTO> atualizar(
            @PathVariable Integer id,
            @RequestBody @Valid FormaPagamentoRequestDTO formaPagamentoRequestDTO) {
        FormaPagamentoResponseDTO formaPagamentoAtualizadaDTO = formaPagamentoService.atualizar(id, formaPagamentoRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(formaPagamentoAtualizadaDTO);
    }

    @Operation(summary = "Remove uma forma de pagamento pelo id")
    @ApiResponse(responseCode = "204", description = "Forma de pagamento removida com sucesso")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        formaPagamentoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

}
