package br.com.ajufood.pedeai.service;

import br.com.ajufood.pedeai.exception.BusinessRuleException;
import br.com.ajufood.pedeai.exception.ConstraintException;
import br.com.ajufood.pedeai.exception.DataIntegrityException;
import br.com.ajufood.pedeai.exception.ObjectNotFoundException;
import br.com.ajufood.pedeai.model.ClienteModel;
import br.com.ajufood.pedeai.model.EnderecoModel;
import br.com.ajufood.pedeai.repository.ClienteRepository;
import br.com.ajufood.pedeai.rest.dto.request.AtualizarClienteRequestDTO;
import br.com.ajufood.pedeai.rest.dto.request.ClienteRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.ClienteResponseDTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviço responsável pelas regras de negócio relacionadas aos clientes.
 *
 * Esta classe faz a ligação entre o Controller e o Repository, centralizando
 * validações, regras de negócio e operações de persistência.
 *
 * Exemplos:
 * clienteService.obterPorId(1);
 * clienteService.salvar(clienteModel);
 */
@Service
public class ClienteService {


    @Autowired
    private ClienteRepository clienteRepository;


    @Autowired
    private ModelMapper modelMapper;

    /**
     * Busca um cliente pelo ID.
     *
     * @param id identificador do cliente
     * @return DTO com os dados do cliente encontrado
     * @throws ObjectNotFoundException quando o cliente não for encontrado
     */
    @Transactional(readOnly = true)
    public ClienteResponseDTO obterPorId(Integer id) {
        ClienteModel cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Cliente com ID " + id + " não encontrado."
                ));

        return modelMapper.map(cliente, ClienteResponseDTO.class);
    }


    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> obterTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }



    @Transactional
    public ClienteResponseDTO salvar(ClienteRequestDTO clienteNovoDTO) {
        try {
            ClienteModel clienteNovoModel = modelMapper.map(clienteNovoDTO, ClienteModel.class);

            EnderecoModel enderecoModel = modelMapper.map(clienteNovoDTO.getEndereco(), EnderecoModel.class);
            clienteNovoModel.addEndereco(enderecoModel);

            validarCpfEmailParaCadastro(clienteNovoModel);

            ClienteModel clienteSalvo = clienteRepository.save(clienteNovoModel);

            return toResponseDTO(clienteSalvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao salvar o cliente " + clienteNovoDTO.getNome() + ".", e
            );
        }
    }

    private ClienteResponseDTO toResponseDTO(ClienteModel cliente) {
        ClienteResponseDTO response = modelMapper.map(cliente, ClienteResponseDTO.class);
        response.setCpf(mascararCpf(cliente.getCpf()));
        return response;
    }

    private String mascararCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) return cpf;
        return "***.***.***-" + cpf.substring(9);
    }

    private void validarEmailParaAtualizacaoParcial(Integer id, String novoEmail) {
        if (novoEmail == null) {
            return;
        }
        clienteRepository.findByEmail(novoEmail)
                .filter(clienteEncontrado -> !clienteEncontrado.getId().equals(id))
                .ifPresent(clienteEncontrado -> {
                    throw new BusinessRuleException(
                            "Já existe outro cliente cadastrado com o e-mail " + novoEmail + "."
                    );
                });
    }

    @Transactional
    public ClienteResponseDTO atualizarParcial(Integer id, AtualizarClienteRequestDTO request) {
        try {
            ClienteModel cliente = clienteRepository.findById(id)
                    .orElseThrow(() -> new ObjectNotFoundException("Cliente com ID " + id + " não encontrado."));

            if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(cliente.getEmail())) {
                validarEmailParaAtualizacaoParcial(id, request.getEmail());
                cliente.setEmail(request.getEmail());
            }

            if (request.getNome() != null) {
                cliente.setNome(request.getNome());
            }

            if (request.getTelefone() != null) {
                cliente.setTelefone(request.getTelefone());
            }


            ClienteModel clienteSalvo = clienteRepository.save(cliente);
            return toResponseDTO(clienteSalvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao atualizar o cliente com ID " + id + ".", e
            );
        }
    }


    @Transactional
    public ClienteResponseDTO atualizar(Integer id, ClienteRequestDTO clienteAtualizadoDTO) {
        try {

            ClienteModel clienteAtualizadoModel = modelMapper.map(clienteAtualizadoDTO, ClienteModel.class);
            ClienteModel clienteExistenteModel = clienteRepository.findById(id)
                    .orElseThrow(() -> new ObjectNotFoundException(
                            "Cliente com ID " + id + " não encontrado."
                    ));
            validarCpfEmailParaAtualizacao(id, clienteExistenteModel);

            clienteExistenteModel.setNome(clienteAtualizadoModel.getNome());
            clienteExistenteModel.setEmail(clienteAtualizadoModel.getEmail());
            clienteExistenteModel.setTelefone(clienteAtualizadoModel.getTelefone());

            ClienteModel clienteSalvo = clienteRepository.save(clienteExistenteModel);

            return toResponseDTO(clienteSalvo);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao atualizar o cliente " + clienteAtualizadoDTO.getNome() + ".", e
            );
        }
    }


    @Transactional
    public void deletar(Integer id) {
        try {
            obterPorId(id);
            clienteRepository.deleteById(id);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Não foi possível excluir o cliente, pois ele possui vínculos com outros registros.", e
            );
        }
    }


    private void validarCpfEmailParaCadastro(ClienteModel cliente) {
        if (clienteRepository.existsByCpf(cliente.getCpf())) {
            throw new BusinessRuleException(
                    "Já existe um cliente cadastrado com o CPF " + cliente.getCpf() + "."
            );
        }

        if (clienteRepository.existsByEmail(cliente.getEmail())) {
            throw new BusinessRuleException(
                    "Já existe um cliente cadastrado com o e-mail " + cliente.getEmail() + "."
            );
        }
    }


    private void validarCpfEmailParaAtualizacao(int id, ClienteModel cliente) {
        clienteRepository.findByCpf(cliente.getCpf())
                .filter(clienteEncontrado -> clienteEncontrado.getId() != id)
                .ifPresent(clienteEncontrado -> {
                    throw new ConstraintException(
                            "Já existe outro cliente cadastrado com o CPF " + cliente.getCpf() + "."
                    );
                });

        clienteRepository.findByEmail(cliente.getEmail())
                .filter(clienteEncontrado -> clienteEncontrado.getId() != id)
                .ifPresent(clienteEncontrado -> {
                    throw new ConstraintException(
                            "Já existe outro cliente cadastrado com o e-mail " + cliente.getEmail() + "."
                    );
                });
    }
}

