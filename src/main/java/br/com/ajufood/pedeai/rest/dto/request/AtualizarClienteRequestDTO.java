package br.com.ajufood.pedeai.rest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class AtualizarClienteRequestDTO {

    @Size(min = 2, max = 128, message = "O Nome deverá ter no mínimo 2 caracteres e no máximo 128 caracteres.")
    private String nome;

    @Pattern(regexp = "\\d{11}", message = "O telefone deve ter 11 numeros.")
    private String telefone;

    @Email(message = "E-mail inválido!")
    @Size(min = 3, max = 256, message = "O E-mail deverá ter no mínimo 3 caracteres e no máximo 256 caracteres.")
    private String email;
}
