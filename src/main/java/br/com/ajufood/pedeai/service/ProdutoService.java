package br.com.ajufood.pedeai.service;

import br.com.ajufood.pedeai.exception.ConstraintException;
import br.com.ajufood.pedeai.exception.DataIntegrityException;
import br.com.ajufood.pedeai.exception.ObjectNotFoundException;
import br.com.ajufood.pedeai.model.CategoriaProdutoModel;
import br.com.ajufood.pedeai.model.ProdutoModel;
import br.com.ajufood.pedeai.repository.CategoriaProdutoRepository;
import br.com.ajufood.pedeai.repository.ProdutoRepository;
import br.com.ajufood.pedeai.rest.dto.request.DisponibilidadeRequestDTO;
import br.com.ajufood.pedeai.rest.dto.request.ProdutoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.ListaProdutosResponseDTO;
import br.com.ajufood.pedeai.rest.dto.response.ProdutoResponseDTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.ajufood.pedeai.exception.BusinessRuleException;
import br.com.ajufood.pedeai.repository.ItensPedidoRepository;

import java.util.ArrayList;
import java.util.List;


@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CategoriaProdutoRepository categoriaProdutoRepository;

    @Autowired
    private ItensPedidoRepository itensPedidoRepository;


    @Transactional(readOnly = true)
    public ProdutoResponseDTO obterPorId(Integer id) {
        ProdutoModel produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Produto com ID " + id + " não encontrado."
                ));

        return toResponseDTO(produto);
    }


    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> obterTodos() {
        return produtoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }


    @Transactional
    public ProdutoResponseDTO salvar(ProdutoRequestDTO produtoNovoDTO) {
        try {

            CategoriaProdutoModel categoria = categoriaProdutoRepository
                    .findById(produtoNovoDTO.getCategoriaProdutoId())
                    .orElseThrow(() -> new ConstraintException("Categoria não existe"));

            ProdutoModel produtoNovoModel = modelMapper.map(produtoNovoDTO, ProdutoModel.class);
            produtoNovoModel.setCategoriaProduto(categoria);

            validarNomeParaCadastro(produtoNovoModel);

            ProdutoModel produtoSalvo = produtoRepository.save(produtoNovoModel);

            return toResponseDTO(produtoSalvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao salvar o produto " + produtoNovoDTO.getNome() + ".", e
            );
        }
    }


    @Transactional
    public ProdutoResponseDTO atualizar(Integer id, ProdutoRequestDTO produtoAtualizadoDTO) {
        try {

            ProdutoModel produtoExistente = produtoRepository.findById(id)
                    .orElseThrow(() -> new ObjectNotFoundException(
                            "Produto com ID " + id + " não encontrado."
                    ));

            CategoriaProdutoModel categoria = categoriaProdutoRepository
                    .findById(produtoAtualizadoDTO.getCategoriaProdutoId())
                    .orElseThrow(() -> new ConstraintException("Categoria não existe"));

            produtoExistente.setNome(produtoAtualizadoDTO.getNome());
            produtoExistente.setDescricao(produtoAtualizadoDTO.getDescricao());
            produtoExistente.setPreco(produtoAtualizadoDTO.getPreco());
            produtoExistente.setDisponivel(produtoAtualizadoDTO.isDisponivel());
            produtoExistente.setCategoriaProduto(categoria);

            ProdutoModel produtoSalvo = produtoRepository.save(produtoExistente);

            return toResponseDTO(produtoSalvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao atualizar o produto " + produtoAtualizadoDTO.getNome() + ".", e
            );
        }
    }


    @Transactional
    public void deletar(Integer id) {
        obterPorId(id);
        boolean possuiItensPedido = itensPedidoRepository.existsByProdutoId(id);

        if (possuiItensPedido) {
            throw new BusinessRuleException(
                    "O produto não pode ser excluido, pois tem pedidos vinculados a ele."
            );

        } produtoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ListaProdutosResponseDTO> listarCardapio(Integer categoriaId) {
        List<ProdutoModel> produtos;

        if (categoriaId != null) {
            produtos = produtoRepository.findByDisponivelTrueAndCategoriaProdutoId(categoriaId);
        } else {
            produtos = produtoRepository.findByDisponivelTrue();
        }

        List<ListaProdutosResponseDTO> lista = new ArrayList<>();

        for (ProdutoModel p : produtos) {
            ListaProdutosResponseDTO dto = new ListaProdutosResponseDTO();
            dto.setId(p.getId());
            dto.setNome(p.getNome());
            dto.setDescricao(p.getDescricao());
            dto.setPreco(p.getPreco());
            dto.setNomeCategoria(p.getCategoriaProduto().getNome());

            lista.add(dto);
        }

        return lista;
    }


    private void validarNomeParaCadastro(ProdutoModel produto) {
        if (produtoRepository.existsByNome(produto.getNome())) {
            throw new ConstraintException(
                    "Já existe um produto cadastrado com o nome " + produto.getNome() + "."
            );
        }


    }
    @Transactional
    public ProdutoResponseDTO alterarDisponibilidade(
            Integer produtoID,
            DisponibilidadeRequestDTO dto) {

        ProdutoModel produto = produtoRepository.findById(produtoID)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Produto com ID " + produtoID + " não encontrado."
                ));

        produto.setDisponivel(dto.getDisponivel());

        ProdutoModel produtoSalvo = produtoRepository.save(produto);

        return toResponseDTO(produtoSalvo);
    }

    private ProdutoResponseDTO toResponseDTO(ProdutoModel produto) {
        ProdutoResponseDTO dto = new ProdutoResponseDTO();
        dto.setId(produto.getId());
        dto.setNome(produto.getNome());
        dto.setDescricao(produto.getDescricao());
        dto.setPreco(produto.getPreco());
        dto.setDisponivel(produto.isDisponivel());
        dto.setCategoriaProdutoId(produto.getCategoriaProduto().getId());
        return dto;
    }
}

