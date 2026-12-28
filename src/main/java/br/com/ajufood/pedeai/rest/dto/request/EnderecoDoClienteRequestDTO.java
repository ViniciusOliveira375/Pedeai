package br.com.ajufood.pedeai.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@Getter
@Setter
public class EnderecoDoClienteRequestDTO {

    @NotBlank(message = "A rua e obrigatoria.")
    private String rua;

    @NotNull(message = "O numero e obrigatorio.")
    private Integer numero;

    private String complemento;

    @NotBlank(message = "O bairro e obrigatorio.")
    private String bairro;

    @NotBlank(message = "A cidade e obrigatoria.")
    private String cidade;

    @NotBlank(message = "O estado e obrigatorio.")
    @Length(min = 2, max = 2, message = "O estado deve ter exatamente 2 caracteres.")
    private String estado;

    @NotBlank(message = "O cep e obrigatorio.")
    private String cep;

    private boolean padrao = false;
}
