package br.com.ajufood.pedeai.service;

import br.com.ajufood.pedeai.exception.ConstraintException;
import br.com.ajufood.pedeai.exception.DataIntegrityException;
import br.com.ajufood.pedeai.exception.ObjectNotFoundException;
import br.com.ajufood.pedeai.model.ItensPedidoModel;
import br.com.ajufood.pedeai.model.PedidoModel;
import br.com.ajufood.pedeai.model.ProdutoModel;
import br.com.ajufood.pedeai.repository.ItensPedidoRepository;
import br.com.ajufood.pedeai.repository.PedidoRepository;
import br.com.ajufood.pedeai.repository.ProdutoRepository;
import br.com.ajufood.pedeai.rest.dto.request.ItensPedidoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.ItensPedidoResponseDTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class ItensPedidoService {

    @Autowired
    private ItensPedidoRepository itensPedidoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;


    @Transactional(readOnly = true)
    public ItensPedidoResponseDTO obterPorId(Long id) {
        ItensPedidoModel itensPedido = itensPedidoRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Item de Pedido com ID " + id + " não encontrado."
                ));

        return toResponseDTO(itensPedido);
    }


    @Transactional(readOnly = true)
    public List<ItensPedidoResponseDTO> obterTodos() {
        return itensPedidoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }


    @Transactional
    public ItensPedidoResponseDTO salvar(ItensPedidoRequestDTO dto) {
        try {

            PedidoModel pedido = pedidoRepository
                    .findById(dto.getPedidoId())
                    .orElseThrow(() -> new ConstraintException("Pedido não existe"));

            ProdutoModel produto = produtoRepository
                    .findById(dto.getProdutoId())
                    .orElseThrow(() -> new ConstraintException("Produto não existe"));

            ItensPedidoModel item = modelMapper.map(dto, ItensPedidoModel.class);
            item.setPedido(pedido);
            item.setProduto(produto);

            ItensPedidoModel salvo = itensPedidoRepository.save(item);

            return toResponseDTO(salvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao salvar o item de pedido.", e
            );
        }
    }


    @Transactional
    public ItensPedidoResponseDTO atualizar(Long id, ItensPedidoRequestDTO dto) {
        try {

            ItensPedidoModel itemExistente = itensPedidoRepository.findById(id)
                    .orElseThrow(() -> new ObjectNotFoundException(
                            "Item de Pedido com ID " + id + " não encontrado."
                    ));

            PedidoModel pedido = pedidoRepository
                    .findById(dto.getPedidoId())
                    .orElseThrow(() -> new ConstraintException("Pedido não existe"));

            ProdutoModel produto = produtoRepository
                    .findById(dto.getProdutoId())
                    .orElseThrow(() -> new ConstraintException("Produto não existe"));

            itemExistente.setQuantidade(dto.getQuantidade());
            itemExistente.setPrecoUnitario(dto.getPrecoUnitario());
            itemExistente.setSubTotal(dto.getSubTotal());
            itemExistente.setPedido(pedido);
            itemExistente.setProduto(produto);

            ItensPedidoModel salvo = itensPedidoRepository.save(itemExistente);

            return toResponseDTO(salvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao atualizar o item de pedido.", e
            );
        }
    }


    @Transactional
    public void deletar(Long id) {
        try {
            obterPorId(id);
            itensPedidoRepository.deleteById(id);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Não foi possível excluir o item de pedido, pois ele possui vínculos com outros registros.", e
            );
        }
    }


    private ItensPedidoResponseDTO toResponseDTO(ItensPedidoModel item) {
        ItensPedidoResponseDTO dto = new ItensPedidoResponseDTO();
        dto.setId(item.getId());
        dto.setQuantidade(item.getQuantidade());
        dto.setPrecoUnitario(item.getPrecoUnitario());
        dto.setSubTotal(item.getSubTotal());
        dto.setPedidoId(item.getPedido().getId());
        dto.setProdutoId(item.getProduto().getId());
        return dto;
    }
}
