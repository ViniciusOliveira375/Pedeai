package br.com.ajufood.pedeai.model.enums;

import java.util.List;

public enum StatusPedido {

    AGUARDANDO_CONFIRMACAO,
    CONFIRMADO,
    EM_PREPARO,
    SAIU_PARA_ENTREGA,
    ENTREGUE,
    CANCELADO;

    public boolean isFinal() {
        return this == ENTREGUE || this == CANCELADO;
    }

    public List<StatusPedido> proximosStatusPermitidos() {
        return switch (this) {
            case AGUARDANDO_CONFIRMACAO -> List.of(CONFIRMADO, CANCELADO);
            case CONFIRMADO -> List.of(EM_PREPARO, CANCELADO);
            case EM_PREPARO -> List.of(SAIU_PARA_ENTREGA, CANCELADO);
            case SAIU_PARA_ENTREGA -> List.of(ENTREGUE, CANCELADO);
            case ENTREGUE, CANCELADO -> List.of();
        };
    }

    public boolean podeMudarPara(StatusPedido novoStatus) {
        return proximosStatusPermitidos().contains(novoStatus);
    }
}
