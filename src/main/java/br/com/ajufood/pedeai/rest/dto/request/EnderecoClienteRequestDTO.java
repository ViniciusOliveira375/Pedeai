package br.com.ajufood.pedeai.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class EnderecoClienteRequestDTO {
    @NotBlank(message = "O endereço é obrigatório.")
    @Size(max = 256, message = "O endereço deve ter no máximo 256 caracteres.")
    private String endereco;

    @NotNull(message = "O número é obrigatório.")
    private Integer numero;

    @Size(max = 256, message = "O complemento deve ter no máximo 256 caracteres.")
    private String complemento;

    @NotBlank(message = "O bairro é obrigatório.")
    @Size(max = 128, message = "O bairro deve ter no máximo 128 caracteres.")
    private String bairro;

    @NotBlank(message = "A cidade é obrigatória.")
    @Size(max = 128, message = "A cidade deve ter no máximo 128 caracteres.")
    private String cidade;

    @NotBlank(message = "O estado é obrigatório.")
    @Size(min = 2, max = 2, message = "O estado deve ter exatamente 2 caracteres.")
    private String estado;

    @NotBlank(message = "O CEP é obrigatório.")
    @Length(min = 8, max = 8, message = "O CEP deverá ter obrigatoriamente 8 dígitos.")
    private String cep;
}
