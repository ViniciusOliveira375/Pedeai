package br.com.ajufood.pedeai.repository;

import br.com.ajufood.pedeai.model.ProdutoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<ProdutoModel, Integer> {


    boolean existsByNome(String nome);

    List<ProdutoModel> findByDisponivelTrue();

    List<ProdutoModel> findByDisponivelTrueAndCategoriaProdutoId(Integer categoriaProdutoId);
}
