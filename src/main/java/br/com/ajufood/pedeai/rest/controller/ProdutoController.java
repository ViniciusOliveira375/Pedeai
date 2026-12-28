package br.com.ajufood.pedeai.rest.controller;

import br.com.ajufood.pedeai.rest.dto.request.ProdutoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.ListaProdutosResponseDTO;
import br.com.ajufood.pedeai.rest.dto.response.ProdutoResponseDTO;
import br.com.ajufood.pedeai.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.ajufood.pedeai.rest.dto.request.DisponibilidadeRequestDTO;
import org.springframework.web.bind.annotation.PatchMapping;

import java.util.List;

@RestController
@RequestMapping("/produto")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @Operation(summary = "Busca um produto pelo id")
    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> obterPorId(@PathVariable Integer id) {
        ProdutoResponseDTO produtoResponseDTO = produtoService.obterPorId(id);
        return ResponseEntity.status(HttpStatus.OK).body(produtoResponseDTO);
    }


    @Operation(summary = "Cadastra um novo produto")
    @ApiResponse(responseCode = "201", description = "Produto criado com sucesso")
    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> salvar(@Valid @RequestBody ProdutoRequestDTO produtoRequestDTO) {
        ProdutoResponseDTO produtoNovo = produtoService.salvar(produtoRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoNovo);
    }


    @Operation(summary = "Atualiza um produto existente")
    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizar(
            @PathVariable Integer id,
            @RequestBody @Valid ProdutoRequestDTO produtoRequestDTO) {
        ProdutoResponseDTO produtoAtualizadoDTO = produtoService.atualizar(id, produtoRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(produtoAtualizadoDTO);
    }


    @Operation(summary = "Remove um produto pelo id")
    @ApiResponse(responseCode = "204", description = "Produto removido com sucesso")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        produtoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Lista produtos no cardapio")
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    @GetMapping
    public ResponseEntity<List<ListaProdutosResponseDTO>> listarCardapio(
            @RequestParam(required = false) Integer categoriaId) {
        return ResponseEntity.ok(produtoService.listarCardapio(categoriaId));
    }

    @PatchMapping("/{produtoID}/disponibilidade")
    public ResponseEntity<ProdutoResponseDTO> alterarDisponibilidade(
            @PathVariable Integer produtoID,
            @Valid @RequestBody DisponibilidadeRequestDTO dto) {

        ProdutoResponseDTO produtoAtualizado = produtoService.alterarDisponibilidade(produtoID, dto);
        return ResponseEntity.ok(produtoAtualizado);
    }
}
