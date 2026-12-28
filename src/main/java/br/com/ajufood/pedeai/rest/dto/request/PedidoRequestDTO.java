package br.com.ajufood.pedeai.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PedidoRequestDTO {

    @NotNull(message = "A Data/Hora é obrigatória.")
    private LocalDateTime dataHora;

    @NotBlank(message = "O Status é obrigatório.")
    @Length(max = 128, message = "O Status deverá ter no máximo 128 caracteres.")
    private String status;

    @NotNull(message = "O Valor Total é obrigatório.")
    private BigDecimal valorTotal;

    @NotNull(message = "O NúmeroID Cliente é obrigatório.")
    private Integer clienteId;

    @NotNull(message = "O NúmeroID Endereço é obrigatório.")
    private Integer enderecoEntregaId;
}
