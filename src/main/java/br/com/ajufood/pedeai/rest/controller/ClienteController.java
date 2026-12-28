package br.com.ajufood.pedeai.rest.controller;

import br.com.ajufood.pedeai.rest.dto.request.AtualizarClienteRequestDTO;
import br.com.ajufood.pedeai.rest.dto.request.ClienteRequestDTO;
import br.com.ajufood.pedeai.rest.dto.request.EnderecoDoClienteRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.ClienteResponseDTO;
import br.com.ajufood.pedeai.rest.dto.response.EnderecoDoClienteResponseDTO;
import br.com.ajufood.pedeai.rest.dto.response.ResumoResponseDTO;
import br.com.ajufood.pedeai.service.ClienteService;
import br.com.ajufood.pedeai.service.EnderecoService;
import br.com.ajufood.pedeai.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/cliente")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private EnderecoService enderecoService;

    @Autowired
    private PedidoService pedidoService;



    @Operation(summary = "Busca um cliente pelo id")
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> obterPorId(@PathVariable Integer id) {
        ClienteResponseDTO clienteResponseDTO = clienteService.obterPorId(id);
        return ResponseEntity.status(HttpStatus.OK).body(clienteResponseDTO);
    }


    @Operation(summary = "Lista todos os clientes")
    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> obterTodos() {
        List<ClienteResponseDTO> clienteResponseDTOS = clienteService.obterTodos();
        return ResponseEntity.ok(clienteResponseDTOS);
    }


    @Operation(summary = "Cadastra um novo cliente")
    @ApiResponse(responseCode = "201", description = "Cliente criado com sucesso")
    @PostMapping
    public ResponseEntity<ClienteResponseDTO> salvar(@Valid @RequestBody ClienteRequestDTO clienteRequestDTO) {
        ClienteResponseDTO clienteNovo = clienteService.salvar(clienteRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteNovo);
    }


    @Operation(summary = "Atualiza um cliente existente")
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> atualizar(
            @PathVariable Integer id,
            @RequestBody @Valid ClienteRequestDTO clienteRequestDTO) {
        ClienteResponseDTO clienteAtualizadoDTO = clienteService.atualizar(id, clienteRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(clienteAtualizadoDTO);
    }


    @Operation(summary = "Remove um cliente pelo id")
    @ApiResponse(responseCode = "204", description = "Cliente removido com sucesso")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        clienteService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Atualiza parcialmente os dados cadastrais de um cliente")
    @PatchMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> atualizarParcial
            ( @PathVariable Integer id, @Valid
            @RequestBody AtualizarClienteRequestDTO request) {
        ClienteResponseDTO responseDTO = clienteService.atualizarParcial(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @Operation(summary = "Adiciona um endereco ao cliente")
    @ApiResponse(responseCode = "201", description = "Endereco criado com sucesso")
    @PostMapping("/{clienteID}/enderecos")
    public ResponseEntity<List<EnderecoDoClienteResponseDTO>> adicionarEndereco(
            @PathVariable Integer clienteID,
            @Valid @RequestBody EnderecoDoClienteRequestDTO dto) {

        List<EnderecoDoClienteResponseDTO> enderecos =
                enderecoService.adicionarEnderecoCliente(clienteID, dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(enderecos);
    }
    @Operation(summary = "Lista o historico de pedidos de um cliente")
    @GetMapping("/{clienteID}/pedidos")
    public ResponseEntity<Page<ResumoResponseDTO>> listarHistoricoPedidos(
            @PathVariable Integer clienteID,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {

        Page<ResumoResponseDTO> pedidos = pedidoService.listarHistoricoPorCliente(
                clienteID, status, pagina, tamanho);
        return ResponseEntity.status(HttpStatus.OK).body(pedidos);
    }
}
