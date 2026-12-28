package br.com.ajufood.pedeai.service;

import br.com.ajufood.pedeai.exception.BusinessRuleException;
import br.com.ajufood.pedeai.exception.ConstraintException;
import br.com.ajufood.pedeai.exception.DataIntegrityException;
import br.com.ajufood.pedeai.exception.ObjectNotFoundException;
import br.com.ajufood.pedeai.model.FormaPagamentoModel;
import br.com.ajufood.pedeai.repository.FormaPagamentoRepository;
import br.com.ajufood.pedeai.rest.dto.request.FormaPagamentoRequestDTO;
import br.com.ajufood.pedeai.rest.dto.response.FormaPagamentoResponseDTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class FormaPagamentoService {


    @Autowired
    private FormaPagamentoRepository formaPagamentoRepository;


    @Autowired
    private ModelMapper modelMapper;


    @Transactional(readOnly = true)
    public FormaPagamentoResponseDTO obterPorId(Integer id) {
        FormaPagamentoModel formaPagamento = formaPagamentoRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Forma de Pagamento com ID " + id + " não encontrada."
                ));

        return modelMapper.map(formaPagamento, FormaPagamentoResponseDTO.class);
    }


    @Transactional(readOnly = true)
    public List<FormaPagamentoResponseDTO> obterTodos() {
        return formaPagamentoRepository.findAll()
                .stream()
                .map(formaPagamento -> modelMapper.map(formaPagamento, FormaPagamentoResponseDTO.class))
                .toList();
    }


    @Transactional
    public FormaPagamentoResponseDTO salvar(FormaPagamentoRequestDTO request) {

        String nomeTratado = request.getNome().trim();

        if (formaPagamentoRepository.existsByNomeIgnoreCase(nomeTratado)) {
            throw new BusinessRuleException("Forma de pagamento já cadastrada.");
        }

        FormaPagamentoModel formaPagamentoNovaModel = new FormaPagamentoModel();
        formaPagamentoNovaModel.setNome(nomeTratado);
        formaPagamentoNovaModel.setDescricao(request.getDescricao());

        try {
            FormaPagamentoModel formaPagamentoSalva = formaPagamentoRepository.save(formaPagamentoNovaModel);
            return modelMapper.map(formaPagamentoSalva, FormaPagamentoResponseDTO.class);

        } catch (DataIntegrityViolationException e) {
            throw new BusinessRuleException("Forma de pagamento já cadastrada.");
        }
    }


    @Transactional
    public FormaPagamentoResponseDTO atualizar(Integer id, FormaPagamentoRequestDTO formaPagamentoAtualizadaDTO) {
        try {

            FormaPagamentoModel formaPagamentoAtualizadaModel = modelMapper.map(formaPagamentoAtualizadaDTO, FormaPagamentoModel.class);
            FormaPagamentoModel formaPagamentoExistenteModel = formaPagamentoRepository.findById(id)
                    .orElseThrow(() -> new ObjectNotFoundException(
                            "Forma de Pagamento com ID " + id + " não encontrada."
                    ));
            validarNomeParaAtualizacao(id, formaPagamentoAtualizadaModel);

            formaPagamentoExistenteModel.setNome(formaPagamentoAtualizadaModel.getNome());
            formaPagamentoExistenteModel.setDescricao(formaPagamentoAtualizadaModel.getDescricao());

            FormaPagamentoModel formaPagamentoSalva = formaPagamentoRepository.save(formaPagamentoExistenteModel);

            return modelMapper.map(formaPagamentoSalva, FormaPagamentoResponseDTO.class);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Erro de integridade ao atualizar a forma de pagamento " + formaPagamentoAtualizadaDTO.getNome() + ".", e
            );
        }
    }

    @Transactional
    public void deletar(Integer id) {
        try {
            obterPorId(id);
            formaPagamentoRepository.deleteById(id);

        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException(
                    "Não foi possível excluir a forma de pagamento, pois ela possui vínculos com outros registros.", e
            );
        }
    }


    private void validarNomeParaCadastro(FormaPagamentoModel formaPagamento) {
        if (formaPagamentoRepository.existsByNome(formaPagamento.getNome())) {
            throw new ConstraintException(
                    "Já existe uma forma de pagamento cadastrada com o nome " + formaPagamento.getNome() + "."
            );
        }
    }


    private void validarNomeParaAtualizacao(int id, FormaPagamentoModel formaPagamento) {
        formaPagamentoRepository.findByNome(formaPagamento.getNome())
                .filter(formaPagamentoEncontrada -> formaPagamentoEncontrada.getId() != id)
                .ifPresent(formaPagamentoEncontrada -> {
                    throw new ConstraintException(
                            "Já existe outra forma de pagamento cadastrada com o nome " + formaPagamento.getNome() + "."
                    );
                });
    }
}
