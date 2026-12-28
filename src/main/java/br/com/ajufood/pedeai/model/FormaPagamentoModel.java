package br.com.ajufood.pedeai.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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
@Table(name = "formaPagamento")

public class FormaPagamentoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @NotBlank(message = "O Nome é obrigatório.")
    @Length(max = 128, message = "O Nome deverá ter no máximo 128 caracteres.")
    @Column(name = "nome", nullable = false,unique = true, length = 128)
    private String nome;

    @Length(max = 256, message = "A Descrição deverá ter no máximo 256 caracteres.")
    @Column(name = "descricao", length = 256)
    private String descricao;

    @OneToMany(mappedBy = "formaPagamento")
    private List<PagamentoModel> pagamentos = new ArrayList<>();

    public void addPagamento(PagamentoModel pagamento) {
        pagamentos.add(pagamento);
        pagamento.setFormaPagamento(this);
    }

    public void removePagamento(PagamentoModel pagamento) {
        pagamentos.remove(pagamento);
        pagamento.setFormaPagamento(null);
    }
}
