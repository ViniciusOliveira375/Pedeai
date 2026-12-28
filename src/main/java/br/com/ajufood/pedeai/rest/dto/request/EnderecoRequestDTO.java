package br.com.ajufood.pedeai.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EnderecoRequestDTO {

    @NotBlank(message = "O Endereço é obrigatório.")
    @Length(max = 256, message = "O Endereço deverá ter no máximo 256 caracteres.")
    private String endereco;

    @NotNull(message = "O Número é obrigatório.")
    private int numero;

    @Length(max = 256, message = "O Complemento deverá ter no máximo 256 caracteres.")
    private String complemento;

    @NotBlank(message = "O Bairro é obrigatório.")
    @Length(max = 128, message = "O Bairro deverá ter no máximo 128 caracteres.")
    private String bairro;

    @NotBlank(message = "A Cidade é obrigatória.")
    @Length(max = 128, message = "A Cidade deverá ter no máximo 128 caracteres.")
    private String cidade;

    @NotBlank(message = "O Estado é obrigatório.")
    @Length(min = 2, max = 2, message = "O Estado deverá ter obrigatoriamente 2 caracteres.")
    private String estado;

    @NotBlank(message = "O CEP é obrigatório.")
    @Length(min = 8, max = 8, message = "O CEP deverá ter obrigatoriamente 8 dígitos.")
    private String cep;

    @NotNull(message = "O NúmeroID Cliente é obrigatório.")
    private Integer clienteId;
}
