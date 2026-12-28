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
@Table(name = "categoriaProduto")
public class CategoriaProdutoModel {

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


    @OneToMany(mappedBy = "categoriaProduto",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY)
    private List<ProdutoModel> produtos = new ArrayList<>();

    public void addProduto(ProdutoModel produto) {
        produtos.add(produto);
        produto.setCategoriaProduto(this);
    }

    public void removeProduto(ProdutoModel produto) {
        produtos.remove(produto);
        produto.setCategoriaProduto(null);
    }
}
