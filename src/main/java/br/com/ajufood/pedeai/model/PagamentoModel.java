package br.com.ajufood.pedeai.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "pagamento")
public class PagamentoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @NotNull(message = "O Valor Pago é obrigatório.")
    @Column(name = "valorPago", nullable = false, precision = 11, scale = 2)
    private BigDecimal valorPago;

    @NotNull(message = "A Data/Hora é obrigatória.")
    @Column(name = "dataHora", nullable = false)
    private LocalDateTime dataHora;


    @NotNull(message = "O Pedido é obrigatório.")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedidoID", nullable = false, unique = true)
    private PedidoModel pedido;


    @NotNull(message = "A Forma de Pagamento é obrigatória.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formaPagamentoID", nullable = false)
    private FormaPagamentoModel formaPagamento;
}
