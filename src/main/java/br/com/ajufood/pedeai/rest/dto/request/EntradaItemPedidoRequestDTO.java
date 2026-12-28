package br.com.ajufood.pedeai.rest.dto.request;

import jakarta.validation.constraints.Min;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class EntradaItemPedidoRequestDTO {

    @NotNull(message = "O produtoID e obrigatorio.")
    private Integer produtoID;

    @NotNull(message = "A quantidade e obrigatoria.")
    @Min(value = 1, message = "A quantidade deve ser maior que zero.")
    private Integer quantidade;
}
