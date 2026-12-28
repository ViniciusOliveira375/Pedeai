package br.com.ajufood.pedeai.repository;

import br.com.ajufood.pedeai.model.FormaPagamentoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface FormaPagamentoRepository extends JpaRepository<FormaPagamentoModel, Integer> {


    Optional<FormaPagamentoModel> findByNome(String nome);


    boolean existsByNome(String nome);

    boolean existsByNomeIgnoreCase(String nome);



}
