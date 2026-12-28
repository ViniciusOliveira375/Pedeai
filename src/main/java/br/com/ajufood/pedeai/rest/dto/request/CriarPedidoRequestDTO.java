package br.com.ajufood.pedeai.rest.dto.request;


import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CriarPedidoRequestDTO {

    @NotNull(message = "O clienteID e obrigatorio.")
    private Integer clienteID;

    @NotNull(message = "O enderecoEntregaID e obrigatorio.")
    private Integer enderecoEntregaID;

    @NotEmpty(message = "O pedido deve ter pelo menos um item.")
    private List<EntradaItemPedidoRequestDTO> itens;
}