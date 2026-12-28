package br.com.ajufood.pedeai.rest.controller;

import br.com.ajufood.pedeai.rest.dto.request.AtualizarStatusPedidoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.request.CriarPedidoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.request.PedidoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.PedidoResponseDTO;
import br.com.ajufood.pedeai.rest.dto.response.ResumoResponseDTO;
import br.com.ajufood.pedeai.rest.dto.response.StatusPedidoResponseDTO;
import br.com.ajufood.pedeai.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/pedido")
public class PedidoController {


    @Autowired
    private PedidoService pedidoService;

    @Operation(summary = "Busca um pedido pelo id")
    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> obterPorId(@PathVariable Integer id) {
        PedidoResponseDTO pedidoResponseDTO = pedidoService.obterPorId(id);
        return ResponseEntity.status(HttpStatus.OK).body(pedidoResponseDTO);
    }

    @Operation(summary = "Lista todos os pedidos")
    @GetMapping
    public ResponseEntity<List<PedidoResponseDTO>> obterTodos() {
        List<PedidoResponseDTO> pedidoResponseDTOS = pedidoService.obterTodos();
        return ResponseEntity.ok(pedidoResponseDTOS);
    }



    @Operation(summary = "Cadastra um novo pedido")
    @ApiResponse(responseCode = "201", description = "Pedido criado com sucesso")
    @PostMapping
    public ResponseEntity<PedidoResponseDTO> salvar(@Valid @RequestBody PedidoRequestDTO pedidoRequestDTO) {
        PedidoResponseDTO pedidoNovo = pedidoService.salvar(pedidoRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoNovo);
    }

    @Operation(summary = "Atualiza um pedido existente")
    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> atualizar(
            @PathVariable Integer id,
            @RequestBody @Valid PedidoRequestDTO pedidoRequestDTO) {
        PedidoResponseDTO pedidoAtualizadoDTO = pedidoService.atualizar(id, pedidoRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(pedidoAtualizadoDTO);
    }

    @Operation(summary = "Remove um pedido pelo id")
    @ApiResponse(responseCode = "204", description = "Pedido removido com sucesso")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        pedidoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
    @Operation(summary = "Cria um pedido com itens e calculo automatico")
    @ApiResponse(responseCode = "201", description = "Pedido criado com sucesso")
    @PostMapping("/calcular")
    public ResponseEntity<ResumoResponseDTO> criarPedido(
            @Valid @RequestBody CriarPedidoRequestDTO dto) {

        ResumoResponseDTO pedido = pedidoService.criarPedido(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedido);
    }

    @Operation(summary = "Atualiza o status de um pedido")
    @ApiResponse(responseCode = "200", description = "Status atualizado com sucesso")
    @PatchMapping("/{pedidoID}/status")
    public ResponseEntity<StatusPedidoResponseDTO> atualizarStatus(
            @PathVariable Integer pedidoID,
            @Valid @RequestBody AtualizarStatusPedidoRequestDTO dto) {

        StatusPedidoResponseDTO response = pedidoService.atualizarStatus(
                pedidoID,
                dto.getNovoStatus()
        );

        return ResponseEntity.ok(response);
    }

}