package br.com.ajufood.pedeai.service;

import br.com.ajufood.pedeai.exception.*;
import br.com.ajufood.pedeai.model.ClienteModel;
import br.com.ajufood.pedeai.model.EnderecoModel;
import br.com.ajufood.pedeai.repository.ClienteRepository;
import br.com.ajufood.pedeai.repository.EnderecoRepository;
import br.com.ajufood.pedeai.rest.dto.request.EnderecoDoClienteRequestDTO;
import br.com.ajufood.pedeai.rest.dto.request.EnderecoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.EnderecoDoClienteResponseDTO;
import br.com.ajufood.pedeai.rest.dto.response.EnderecoResponseDTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnderecoService {


    @Autowired
    private EnderecoRepository enderecoRepository;


    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ClienteRepository clienteRepository;


    @Transactional(readOnly = true)
    public EnderecoResponseDTO obterPorId(Integer id) {
        EnderecoModel endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Endereço com ID " + id + " não encontrado."
                ));

        EnderecoResponseDTO response = modelMapper.map(endereco, EnderecoResponseDTO.class);
        response.setClienteId(endereco.getCliente().getId());
        return response;
    }


    @Transactional(readOnly = true)
    public List<EnderecoResponseDTO> obterTodos() {
        return enderecoRepository.findAll()
                .stream()
                .map(endereco -> {
                    EnderecoResponseDTO response = modelMapper.map(endereco, EnderecoResponseDTO.class);
                    response.setClienteId(endereco.getCliente().getId());
                    return response;
                })
                .toList();
    }

    @Transactional
    public EnderecoResponseDTO salvar(EnderecoRequestDTO enderecoNovoDTO) {
        try {

            ClienteModel cliente = clienteRepository.findById(enderecoNovoDTO.getClienteId()).orElse(null);

            if (cliente == null) {
                throw new ConstraintException("Cliente não existe");
            }

            EnderecoModel enderecoNovoModel = modelMapper.map(enderecoNovoDTO, EnderecoModel.class);
            enderecoNovoModel.setCliente(cliente);

            EnderecoModel enderecoSalvo = enderecoRepository.save(enderecoNovoModel);
            EnderecoResponseDTO response = modelMapper.map(enderecoSalvo, EnderecoResponseDTO.class);
            response.setClienteId(enderecoSalvo.getCliente().getId());
            return response;

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao salvar o endereço.", e
            );
        }
    }


    @Transactional
    public EnderecoResponseDTO atualizar(Integer id, EnderecoRequestDTO dto) {

        EnderecoModel endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Endereço com ID " + id + " não encontrado."
                ));

        ClienteModel cliente = clienteRepository
                .findById(dto.getClienteId())
                .orElseThrow(() -> new ConstraintException(
                        "Cliente não existe"
                ));

        endereco.setEndereco(dto.getEndereco());
        endereco.setNumero(dto.getNumero());
        endereco.setComplemento(dto.getComplemento());
        endereco.setBairro(dto.getBairro());
        endereco.setCidade(dto.getCidade());
        endereco.setEstado(dto.getEstado());
        endereco.setCep(dto.getCep());
        endereco.setCliente(cliente);

        EnderecoModel salvo = enderecoRepository.save(endereco);

        return modelMapper.map(salvo, EnderecoResponseDTO.class);
    }

    private EnderecoDoClienteResponseDTO toEnderecoDoClienteResponseDTO(EnderecoModel endereco) {
        EnderecoDoClienteResponseDTO dto = new EnderecoDoClienteResponseDTO();

        dto.setId(endereco.getId());
        dto.setRua(endereco.getEndereco());
        dto.setNumero(endereco.getNumero());
        dto.setComplemento(endereco.getComplemento());
        dto.setBairro(endereco.getBairro());
        dto.setCidade(endereco.getCidade());
        dto.setEstado(endereco.getEstado());
        dto.setCep(endereco.getCep());
        dto.setPadrao(endereco.isPadrao());

        return dto;
    }

    @Transactional
    public List<EnderecoDoClienteResponseDTO> adicionarEnderecoCliente(
            Integer clienteId,
            EnderecoDoClienteRequestDTO dto) {

        ClienteModel cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Cliente com ID " + clienteId + " nao encontrado."
                ));

        List<EnderecoModel> enderecos = enderecoRepository.findByClienteId(clienteId);

        if (enderecos.size() >= 5) {
            throw new UnprocessableEntityException(
                    "O cliente ja possui o limite maximo de 5 enderecos."
            );
        }

        boolean enderecoDuplicado = enderecoRepository
                .existsByClienteIdAndEnderecoIgnoreCaseAndNumeroAndCep(
                        clienteId,
                        dto.getRua(),
                        dto.getNumero(),
                        dto.getCep()
                );

        if (enderecoDuplicado) {
            throw new BusinessRuleException(
                    "Ja existe um endereco igual cadastrado para este cliente."
            );
        }

        if (dto.isPadrao()) {
            for (EnderecoModel enderecoExistente : enderecos) {
                enderecoExistente.setPadrao(false);
            }
        }

        EnderecoModel novoEndereco = new EnderecoModel();
        novoEndereco.setEndereco(dto.getRua());
        novoEndereco.setNumero(dto.getNumero());
        novoEndereco.setComplemento(dto.getComplemento());
        novoEndereco.setBairro(dto.getBairro());
        novoEndereco.setCidade(dto.getCidade());
        novoEndereco.setEstado(dto.getEstado());
        novoEndereco.setCep(dto.getCep());
        novoEndereco.setPadrao(dto.isPadrao());
        novoEndereco.setCliente(cliente);

        enderecoRepository.save(novoEndereco);

        return enderecoRepository.findByClienteId(clienteId)
                .stream()
                .map(this::toEnderecoDoClienteResponseDTO)
                .toList();
    }


    @Transactional
    public void deletar(Integer id) {
        try {
            obterPorId(id);
            enderecoRepository.deleteById(id);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Não foi possível excluir o endereço, pois ele possui vínculos com outros registros.", e
            );
        }
    }

}
