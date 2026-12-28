package br.com.ajufood.pedeai.repository;

import br.com.ajufood.pedeai.model.EnderecoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnderecoRepository extends JpaRepository<EnderecoModel, Integer> {

    boolean existsByClienteIdAndEnderecoIgnoreCaseAndNumeroAndCep(
            Integer clienteId,
            String endereco,
            int numero,
            String cep
    );

    List<EnderecoModel> findByClienteId(Integer clienteId);


}
