package br.com.ajufood.pedeai.repository;

import br.com.ajufood.pedeai.model.PagamentoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagamentoRepository extends JpaRepository<PagamentoModel, Integer> {


    boolean existsByPedidoId(Integer pedidoId);

}
