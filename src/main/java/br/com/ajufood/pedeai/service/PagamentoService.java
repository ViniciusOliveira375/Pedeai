package br.com.ajufood.pedeai.service;

import br.com.ajufood.pedeai.exception.ConstraintException;
import br.com.ajufood.pedeai.exception.DataIntegrityException;
import br.com.ajufood.pedeai.exception.ObjectNotFoundException;
import br.com.ajufood.pedeai.model.FormaPagamentoModel;
import br.com.ajufood.pedeai.model.PagamentoModel;
import br.com.ajufood.pedeai.model.PedidoModel;
import br.com.ajufood.pedeai.repository.FormaPagamentoRepository;
import br.com.ajufood.pedeai.repository.PagamentoRepository;
import br.com.ajufood.pedeai.repository.PedidoRepository;
import br.com.ajufood.pedeai.rest.dto.request.PagamentoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.PagamentoResponseDTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class PagamentoService {

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private FormaPagamentoRepository formaPagamentoRepository;


    @Transactional(readOnly = true)
    public PagamentoResponseDTO obterPorId(Integer id) {
        PagamentoModel pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Pagamento com ID " + id + " não encontrado."
                ));

        return toResponseDTO(pagamento);
    }


    @Transactional(readOnly = true)
    public List<PagamentoResponseDTO> obterTodos() {
        return pagamentoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }


    @Transactional
    public PagamentoResponseDTO salvar(PagamentoRequestDTO pagamentoNovoDTO) {
        try {

            PedidoModel pedido = pedidoRepository
                    .findById(pagamentoNovoDTO.getPedidoID())
                    .orElseThrow(() -> new ConstraintException("Pedido não existe"));

            FormaPagamentoModel formaPagamento = formaPagamentoRepository
                    .findById(pagamentoNovoDTO.getFormaPagamentoId())
                    .orElseThrow(() -> new ConstraintException("Forma de pagamento não existe"));

            if (pagamentoRepository.existsByPedidoId(pedido.getId())) {
                throw new ConstraintException(
                        "Já existe um pagamento registrado para o pedido " + pedido.getId() + "."
                );
            }

            PagamentoModel pagamentoNovoModel = modelMapper.map(pagamentoNovoDTO, PagamentoModel.class);
            pagamentoNovoModel.setPedido(pedido);
            pagamentoNovoModel.setFormaPagamento(formaPagamento);

            PagamentoModel pagamentoSalvo = pagamentoRepository.save(pagamentoNovoModel);

            return toResponseDTO(pagamentoSalvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao salvar o pagamento.", e
            );
        }
    }


    @Transactional
    public PagamentoResponseDTO atualizar(Integer id, PagamentoRequestDTO pagamentoAtualizadoDTO) {
        try {

            PagamentoModel pagamentoExistente = pagamentoRepository.findById(id)
                    .orElseThrow(() -> new ObjectNotFoundException(
                            "Pagamento com ID " + id + " não encontrado."
                    ));

            PedidoModel pedido = pedidoRepository
                    .findById(pagamentoAtualizadoDTO.getPedidoID())
                    .orElseThrow(() -> new ConstraintException("Pedido não existe"));

            FormaPagamentoModel formaPagamento = formaPagamentoRepository
                    .findById(pagamentoAtualizadoDTO.getFormaPagamentoId())
                    .orElseThrow(() -> new ConstraintException("Forma de pagamento não existe"));

            pagamentoExistente.setValorPago(pagamentoAtualizadoDTO.getValorPago());
            pagamentoExistente.setDataHora(pagamentoAtualizadoDTO.getDataHora());
            pagamentoExistente.setPedido(pedido);
            pagamentoExistente.setFormaPagamento(formaPagamento);

            PagamentoModel pagamentoSalvo = pagamentoRepository.save(pagamentoExistente);

            return toResponseDTO(pagamentoSalvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao atualizar o pagamento.", e
            );
        }
    }


    @Transactional
    public void deletar(Integer id) {
        try {
            obterPorId(id);
            pagamentoRepository.deleteById(id);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Não foi possível excluir o pagamento, pois ele possui vínculos com outros registros.", e
            );
        }
    }


    private PagamentoResponseDTO toResponseDTO(PagamentoModel pagamento) {
        PagamentoResponseDTO dto = new PagamentoResponseDTO();
        dto.setId(pagamento.getId());
        dto.setValorPago(pagamento.getValorPago());
        dto.setDataHora(pagamento.getDataHora());
        dto.setPedidoId(pagamento.getPedido().getId());
        dto.setFormaPagamentoId(pagamento.getFormaPagamento().getId());
        return dto;
    }
}
