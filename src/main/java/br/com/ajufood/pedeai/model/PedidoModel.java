package br.com.ajufood.pedeai.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "pedido")
public class PedidoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @NotNull(message = "A Data/Hora é obrigatória.")
    @Column(name = "dataHora", nullable = false)
    private LocalDateTime dataHora;

    @NotBlank(message = "O Status é obrigatório.")
    @Length(max = 128, message = "O Status deverá ter no máximo 128 caracteres.")
    @Column(name = "status", nullable = false, length = 128)
    private String status;

    @NotNull(message = "O Valor Total é obrigatório.")
    @Column(name = "valorTotal", nullable = false, precision = 11, scale = 2)
    private BigDecimal valorTotal;

    @NotNull(message = "O Cliente é obrigatório.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clientID", nullable = false)
    private ClienteModel cliente;


    @NotNull(message = "O Endereço de Entrega é obrigatório.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enderecoEntregaID", nullable = false)
    private EnderecoModel enderecoEntrega;


    @OneToMany(mappedBy = "pedido",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY)
    private List<ItensPedidoModel> itensPedido;


    @OneToOne(mappedBy = "pedido",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY)
    private PagamentoModel pagamento;
}
