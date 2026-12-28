package br.com.ajufood.pedeai.rest.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItensPedidoRequestDTO {

    @NotNull(message = "A Quantidade é obrigatória.")
    private int quantidade;

    @NotNull(message = "O Preço Unitário é obrigatório.")
    private BigDecimal precoUnitario;

    @NotNull(message = "O Subtotal é obrigatório.")
    private BigDecimal subTotal;

    @NotNull(message = "O NúmeroID pedido é obrigatório.")
    private Integer pedidoId;

    @NotNull(message = "O NúmeroID produto é obrigatório.")
    private Integer produtoId;
}
