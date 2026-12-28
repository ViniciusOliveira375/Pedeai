package br.com.ajufood.pedeai.rest.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EnderecoDoClienteResponseDTO {

    private Integer id;
    private String rua;
    private int numero;
    private String complemento;
    private String bairro;
    private String cidade;
    private String estado;
    private String cep;
    private boolean padrao;
}
