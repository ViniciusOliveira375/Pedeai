package br.com.ajufood.pedeai.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "endereco")
public class EnderecoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @NotBlank(message = "O Endereço é obrigatório.")
    @Length(max = 256, message = "O Endereço deverá ter no máximo 256 caracteres.")
    @Column(name = "endereco", nullable = false, length = 256)
    private String endereco;

    @NotNull(message = "O Número é obrigatório.")
    @Column(name = "numero", nullable = false)
    private int numero;

    @Length(max = 256, message = "O Complemento deverá ter no máximo 256 caracteres.")
    @Column(name = "complemento", length = 256)
    private String complemento;

    @NotBlank(message = "O Bairro é obrigatório.")
    @Length(max = 128, message = "O Bairro deverá ter no máximo 128 caracteres.")
    @Column(name = "bairro", nullable = false, length = 128)
    private String bairro;

    @NotBlank(message = "A Cidade é obrigatória.")
    @Length(max = 128, message = "A Cidade deverá ter no máximo 128 caracteres.")
    @Column(name = "cidade", nullable = false, length = 128)
    private String cidade;

    @NotBlank(message = "O Estado é obrigatório.")
    @Length(min = 2, max = 2, message = "O Estado deverá ter obrigatoriamente 2 caracteres.")
    @Column(name = "estado", nullable = false, length = 2)
    private String estado;

    @NotBlank(message = "O CEP é obrigatório.")
    @Length(min = 8, max = 8, message = "O CEP deverá ter obrigatoriamente 8 dígitos.")
    @Column(name = "cep", nullable = false, length = 8)
    private String cep;

    @Column(name = "padrao", nullable = false)
    private boolean padrao;

    @NotNull(message = "O Cliente é obrigatório.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clientID", nullable = false)
    private ClienteModel cliente;

    @OneToMany(mappedBy = "enderecoEntrega")
    private List<PedidoModel> pedidos = new ArrayList<>();


    public void addPedido(PedidoModel pedido) {
        pedidos.add(pedido);
        pedido.setEnderecoEntrega(this);
    }

    public void removePedido(PedidoModel pedido) {
        pedidos.remove(pedido);
        pedido.setEnderecoEntrega(null);
    }
}
