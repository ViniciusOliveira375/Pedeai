package br.com.ajufood.pedeai.repository;

import br.com.ajufood.pedeai.model.PedidoModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<PedidoModel, Integer> {


    @Query(
            value = """
                SELECT p.id
                FROM PedidoModel p
                WHERE p.cliente.id = :clienteId
                AND (:status IS NULL OR LOWER(p.status) = LOWER(:status))
                ORDER BY p.dataHora DESC
                """,
            countQuery = """
                SELECT COUNT(p)
                FROM PedidoModel p
                WHERE p.cliente.id = :clienteId
                AND (:status IS NULL OR LOWER(p.status) = LOWER(:status))
                """
    )
    Page<Integer> buscarIdsHistoricoPorCliente(
            @Param("clienteId") Integer clienteId,
            @Param("status") String status,
            Pageable pageable);
    @Query("""
        SELECT DISTINCT p
        FROM PedidoModel p
        JOIN FETCH p.itensPedido i
        JOIN FETCH i.produto produto
        JOIN FETCH p.enderecoEntrega endereco
        WHERE p.id IN :ids
        ORDER BY p.dataHora DESC
        """)
    List<PedidoModel> buscarPedidoIds(@Param("ids") List<Integer> ids);

}
