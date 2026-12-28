package br.com.ajufood.pedeai.rest.dto.request;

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
public class ProdutoRequestDTO {

    @NotBlank(message = "O Nome é obrigatório.")
    @Length(max = 128, message = "O Nome deverá ter no máximo 128 caracteres.")
    private String nome;

    @Length(max = 256, message = "A Descrição deverá ter no máximo 256 caracteres.")
    private String descricao;

    @NotNull(message = "O Preço é obrigatório.")
    private BigDecimal preco;

    @NotNull(message = "O campo Disponível é obrigatório.")
    private boolean disponivel;

    @NotNull(message = "O NúmeroID categoriaProduto é obrigatório.")
    private Integer categoriaProdutoId;
}
