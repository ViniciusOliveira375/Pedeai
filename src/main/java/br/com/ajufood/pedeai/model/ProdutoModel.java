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

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "produto")
public class ProdutoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @NotBlank(message = "O Nome é obrigatório.")
    @Length(max = 128, message = "O Nome deverá ter no máximo 128 caracteres.")
    @Column(name = "nome", nullable = false, length = 128)
    private String nome;

    @Length(max = 256, message = "A Descrição deverá ter no máximo 256 caracteres.")
    @Column(name = "descricao", length = 256)
    private String descricao;

    @NotNull(message = "O Preço é obrigatório.")
    @Column(name = "preco", nullable = false, precision = 11, scale = 2)
    private BigDecimal preco;

    @NotNull(message = "O campo Disponível é obrigatório.")
    @Column(name = "disponivel", nullable = false)
    private boolean disponivel;


    @NotNull(message = "A Categoria do Produto é obrigatória.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoriaProdutoID", nullable = false)
    private CategoriaProdutoModel categoriaProduto;
}
