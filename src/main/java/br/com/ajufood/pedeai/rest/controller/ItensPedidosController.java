package br.com.ajufood.pedeai.rest.controller;


import br.com.ajufood.pedeai.rest.dto.request.ItensPedidoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.ItensPedidoResponseDTO;
import br.com.ajufood.pedeai.service.ItensPedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/itensPedidos")
public class ItensPedidosController {

    @Autowired
    private ItensPedidoService itensPedidoService;

    @Operation(summary = "Busca um item do pedido pelo id")
    @GetMapping("/{id}")
    public ResponseEntity<ItensPedidoResponseDTO> obterPorId(@PathVariable Long id) {
        ItensPedidoResponseDTO itensPedidoResponseDTO = itensPedidoService.obterPorId(id);
        return ResponseEntity.status(HttpStatus.OK).body(itensPedidoResponseDTO);
    }

    @Operation(summary = "Lista todos os itens de pedido")
    @GetMapping
    public ResponseEntity<List<ItensPedidoResponseDTO>> obterTodos() {
        List<ItensPedidoResponseDTO> itensPedidoResponseDTOS = itensPedidoService.obterTodos();
        return ResponseEntity.ok(itensPedidoResponseDTOS);
    }


    @Operation(summary = "Cadastra um novo item de pedido")
    @ApiResponse(responseCode = "201", description = "Item de pedido criado com sucesso")
    @PostMapping
    public ResponseEntity<ItensPedidoResponseDTO> salvar(@Valid @RequestBody ItensPedidoRequestDTO itensPedidoRequestDTO) {
        ItensPedidoResponseDTO itemNovo = itensPedidoService.salvar(itensPedidoRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(itemNovo);
    }

    @Operation(summary = "Atualiza um item de pedido existente")
    @PutMapping("/{id}")
    public ResponseEntity<ItensPedidoResponseDTO> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid ItensPedidoRequestDTO itensPedidoRequestDTO) {
        ItensPedidoResponseDTO itemAtualizadoDTO = itensPedidoService.atualizar(id, itensPedidoRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(itemAtualizadoDTO);
    }

    @Operation(summary = "Remove um item de pedido pelo id")
    @ApiResponse(responseCode = "204", description = "Item de pedido removido com sucesso")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        itensPedidoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
