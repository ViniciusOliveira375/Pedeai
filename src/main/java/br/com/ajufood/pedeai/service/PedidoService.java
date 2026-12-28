package br.com.ajufood.pedeai.service;

import br.com.ajufood.pedeai.exception.*;
import br.com.ajufood.pedeai.model.*;
import br.com.ajufood.pedeai.model.enums.StatusPedido;
import br.com.ajufood.pedeai.repository.ClienteRepository;
import br.com.ajufood.pedeai.repository.EnderecoRepository;
import br.com.ajufood.pedeai.repository.PedidoRepository;
import br.com.ajufood.pedeai.repository.ProdutoRepository;
import br.com.ajufood.pedeai.rest.dto.request.CriarPedidoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.request.EntradaItemPedidoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.request.PedidoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.ItemPedidoResponseDTO;
import br.com.ajufood.pedeai.rest.dto.response.PedidoResponseDTO;
import br.com.ajufood.pedeai.rest.dto.response.ResumoResponseDTO;
import br.com.ajufood.pedeai.rest.dto.response.StatusPedidoResponseDTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private EnderecoRepository enderecoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;


    @Transactional(readOnly = true)
    public PedidoResponseDTO obterPorId(Integer id) {
        PedidoModel pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Pedido com ID " + id + " não encontrado."
                ));

        return toResponseDTO(pedido);
    }


    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> obterTodos() {
        return pedidoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ResumoResponseDTO> listarHistoricoPorCliente(
            Integer clienteId,
            String status,
            int pagina,
            int tamanho) {

        validarEntradaHistorico(clienteId, pagina, tamanho);

        if (!clienteRepository.existsById(clienteId)) {
            throw new ObjectNotFoundException(
                    "Cliente com ID " + clienteId + " nao encontrado."
            );
        }

        String statusFiltro = normalizarStatus(status);

        Pageable pageable = PageRequest.of(
                pagina,
                tamanho,
                Sort.by("dataHora").descending()
        );

        Page<Integer> pedidosIds = pedidoRepository.buscarIdsHistoricoPorCliente(
                clienteId, statusFiltro, pageable);

        if (pedidosIds.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, pedidosIds.getTotalElements());
        }

        List<ResumoResponseDTO> pedidos = pedidoRepository
                .buscarPedidoIds(pedidosIds.getContent())
                .stream()
                .map(this::toPedidoResumoResponseDTO)
                .toList();

        return new PageImpl<>(pedidos, pageable, pedidosIds.getTotalElements());
    }

    private void validarEntradaHistorico(Integer clienteId, int pagina, int tamanho) {
        if (clienteId == null) {
            throw new ConstraintException("O clienteID e obrigatorio.");
        }

        if (clienteId <= 0) {
            throw new ConstraintException("O clienteID deve ser maior que zero.");
        }

        if (pagina < 0) {
            throw new ConstraintException("A pagina tem que ser 0 ou maior.");
        }

        if (tamanho <= 0) {
            throw new ConstraintException("O tamanho tem que ser maior ou igual a zero.");
        }
    }

    private String normalizarStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        return status.trim().toUpperCase();
    }

    @Transactional
    public ResumoResponseDTO criarPedido(CriarPedidoRequestDTO dto) {
        validarProdutosDuplicados(dto.getItens());

        ClienteModel cliente = clienteRepository.findById(dto.getClienteID())
                .orElseThrow(() -> new ObjectNotFoundException("Cliente nao encontrado."));

        EnderecoModel endereco = enderecoRepository.findById(dto.getEnderecoEntregaID())
                .orElseThrow(() -> new ObjectNotFoundException("Endereco nao encontrado."));

        if (!endereco.getCliente().getId().equals(cliente.getId())) {
            throw new BusinessRuleException("O endereco informado nao pertence ao cliente.");
        }

        PedidoModel pedido = new PedidoModel();
        pedido.setCliente(cliente);
        pedido.setEnderecoEntrega(endereco);
        pedido.setDataHora(LocalDateTime.now());
        pedido.setStatus("AGUARDANDO_CONFIRMACAO");

        List<ItensPedidoModel> itensPedido = new ArrayList<>();
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (EntradaItemPedidoRequestDTO itemDTO : dto.getItens()) {
            ProdutoModel produto = produtoRepository.findById(itemDTO.getProdutoID())
                    .orElseThrow(() -> new BusinessRuleException("Produto nao encontrado."));

            if (!produto.isDisponivel()) {
                throw new BusinessRuleException("Produto indisponivel.");
            }

            BigDecimal precoUnitario = produto.getPreco();
            BigDecimal subtotal = precoUnitario.multiply(BigDecimal.valueOf(itemDTO.getQuantidade()));

            ItensPedidoModel item = new ItensPedidoModel();
            item.setPedido(pedido);
            item.setProduto(produto);
            item.setQuantidade(itemDTO.getQuantidade());
            item.setPrecoUnitario(precoUnitario);
            item.setSubTotal(subtotal);

            itensPedido.add(item);
            valorTotal = valorTotal.add(subtotal);
        }

        pedido.setValorTotal(valorTotal);
        pedido.setItensPedido(itensPedido);

        PedidoModel pedidoSalvo = pedidoRepository.save(pedido);

        return toPedidoResumoResponseDTO(pedidoSalvo);
    }

    @Transactional
    public PedidoResponseDTO salvar(PedidoRequestDTO pedidoNovoDTO) {
        try {

            ClienteModel cliente = clienteRepository
                    .findById(pedidoNovoDTO.getClienteId())
                    .orElseThrow(() -> new ConstraintException("Cliente não existe"));

            EnderecoModel endereco = enderecoRepository
                    .findById(pedidoNovoDTO.getEnderecoEntregaId())
                    .orElseThrow(() -> new ConstraintException("Endereço não existe"));

            PedidoModel pedidoNovoModel = modelMapper.map(pedidoNovoDTO, PedidoModel.class);
            pedidoNovoModel.setCliente(cliente);
            pedidoNovoModel.setEnderecoEntrega(endereco);

            PedidoModel pedidoSalvo = pedidoRepository.save(pedidoNovoModel);

            return toResponseDTO(pedidoSalvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao salvar o pedido.", e
            );
        }
    }


    @Transactional
    public PedidoResponseDTO atualizar(Integer id, PedidoRequestDTO pedidoAtualizadoDTO) {
        try {

            PedidoModel pedidoExistenteModel = pedidoRepository.findById(id)
                    .orElseThrow(() -> new ObjectNotFoundException(
                            "Pedido com ID " + id + " não encontrado."
                    ));

            ClienteModel cliente = clienteRepository
                    .findById(pedidoAtualizadoDTO.getClienteId())
                    .orElseThrow(() -> new ConstraintException("Cliente não existe"));

            EnderecoModel endereco = enderecoRepository
                    .findById(pedidoAtualizadoDTO.getEnderecoEntregaId())
                    .orElseThrow(() -> new ConstraintException("Endereço não existe"));

            pedidoExistenteModel.setDataHora(pedidoAtualizadoDTO.getDataHora());
            pedidoExistenteModel.setStatus(pedidoAtualizadoDTO.getStatus());
            pedidoExistenteModel.setValorTotal(pedidoAtualizadoDTO.getValorTotal());
            pedidoExistenteModel.setCliente(cliente);
            pedidoExistenteModel.setEnderecoEntrega(endereco);

            PedidoModel pedidoSalvo = pedidoRepository.save(pedidoExistenteModel);

            return toResponseDTO(pedidoSalvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao atualizar o pedido.", e
            );
        }
    }


    @Transactional
    public void deletar(Integer id) {
        try {
            obterPorId(id);
            pedidoRepository.deleteById(id);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Não foi possível excluir o pedido, pois ele possui vínculos com outros registros.", e
            );
        }
    }

    private void validarProdutosDuplicados(List<EntradaItemPedidoRequestDTO> itens) {
        Set<Integer> produtosIds = new HashSet<>();

        for (EntradaItemPedidoRequestDTO item : itens) {
            if (!produtosIds.add(item.getProdutoID())) {
                throw new ConstraintException("Produto duplicado na lista de itens.");
            }
        }
    }

    @Transactional
    public StatusPedidoResponseDTO atualizarStatus(
            Integer pedidoId,
            String novoStatusTexto) {

        PedidoModel pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Pedido com ID " + pedidoId + " nao encontrado."
                ));

        StatusPedido statusAtual = converterStatus(pedido.getStatus());
        StatusPedido novoStatus = converterStatus(novoStatusTexto);

        if (statusAtual.isFinal()) {
            throw new UnprocessableEntityException(
                    "O pedido esta em estado final e nao pode ser alterado."
            );
        }

        if (!statusAtual.podeMudarPara(novoStatus)) {
            throw new UnprocessableEntityException(
                    "Transicao invalida. Status possiveis a partir de "
                            + statusAtual + ": "
                            + statusAtual.proximosStatusPermitidos()
            );
        }

        String statusAnterior = pedido.getStatus();

        pedido.setStatus(novoStatus.name());
        PedidoModel pedidoSalvo = pedidoRepository.save(pedido);

        StatusPedidoResponseDTO dto = new StatusPedidoResponseDTO();
        dto.setId(pedidoSalvo.getId());
        dto.setStatusAnterior(statusAnterior);
        dto.setStatusAtual(pedidoSalvo.getStatus());
        dto.setDataHoraAtualizacao(LocalDateTime.now());

        return dto;
    }

    private StatusPedido converterStatus(String status) {
        try {
            return StatusPedido.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ConstraintException("Status invalido: " + status);
        }
    }

    private ResumoResponseDTO toPedidoResumoResponseDTO(PedidoModel pedido) {
        EnderecoModel endereco = pedido.getEnderecoEntrega();

        ResumoResponseDTO dto = new ResumoResponseDTO();
        dto.setId(pedido.getId());
        dto.setDataHora(pedido.getDataHora());
        dto.setStatus(pedido.getStatus());
        dto.setValorTotal(pedido.getValorTotal());
        dto.setRua(endereco.getEndereco());
        dto.setNumero(endereco.getNumero());
        dto.setBairro(endereco.getBairro());
        dto.setCidade(endereco.getCidade());
        dto.setItens(pedido.getItensPedido()
                .stream()
                .map(item -> new ItemPedidoResponseDTO(
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getSubTotal()))
                .toList());
        return dto;
    }



    private PedidoResponseDTO toResponseDTO(PedidoModel pedido) {
        PedidoResponseDTO dto = new PedidoResponseDTO();
        dto.setId(pedido.getId());
        dto.setDataHora(pedido.getDataHora());
        dto.setStatus(pedido.getStatus());
        dto.setValorTotal(pedido.getValorTotal());
        dto.setClienteId(pedido.getCliente().getId());
        dto.setEnderecoEntregaId(pedido.getEnderecoEntrega().getId());
        return dto;
    }
}
