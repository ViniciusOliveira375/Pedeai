package br.com.ajufood.pedeai.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AtualizarStatusPedidoRequestDTO {

    @NotBlank(message = "O novoStatus e obrigatorio.")
    private String novoStatus;
}