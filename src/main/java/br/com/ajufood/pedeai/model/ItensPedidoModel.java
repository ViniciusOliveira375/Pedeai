package br.com.ajufood.pedeai.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "itensPedido")
public class ItensPedidoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull(message = "A Quantidade é obrigatória.")
    @Column(name = "quantidade", nullable = false)
    private int quantidade;

    @NotNull(message = "O Preço Unitário é obrigatório.")
    @Column(name = "precoUnitario", nullable = false, precision = 11, scale = 2)
    private BigDecimal precoUnitario;

    @NotNull(message = "O Subtotal é obrigatório.")
    @Column(name = "subTotal", nullable = false, precision = 11, scale = 2)
    private BigDecimal subTotal;


    @NotNull(message = "O Pedido é obrigatório.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedidoID", nullable = false)
    private PedidoModel pedido;


    @NotNull(message = "O Produto é obrigatório.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produtoID", nullable = false)
    private ProdutoModel produto;
}
