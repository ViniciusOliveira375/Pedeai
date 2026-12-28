package br.com.ajufood.pedeai.rest.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DisponibilidadeRequestDTO {

    @NotNull(message = "O campo disponível é obrigatório.")
    private Boolean disponivel;
}