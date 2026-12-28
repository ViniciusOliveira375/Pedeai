package br.com.ajufood.pedeai.rest.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItensPedidoResponseDTO {
    private Long id;
    private int quantidade;
    private BigDecimal precoUnitario;
    private BigDecimal subTotal;
    private Integer pedidoId;
    private Integer produtoId;
}
