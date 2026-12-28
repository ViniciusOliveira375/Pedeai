package br.com.ajufood.pedeai.rest.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PagamentoRequestDTO {

    @NotNull(message = "O Valor Pago é obrigatório.")
    private BigDecimal valorPago;

    @NotNull(message = "A Data/Hora é obrigatória.")
    private LocalDateTime dataHora;

    @NotNull(message = "O NúmeroID Pedido é obrigatório.")
    private Integer pedidoID;

    @NotNull(message = "O NúmeroID FormaPagamento é obrigatório.")
    private Integer formaPagamentoId;
}
