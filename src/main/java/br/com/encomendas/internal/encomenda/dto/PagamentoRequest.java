package br.com.encomendas.internal.encomenda.dto;

import br.com.encomendas.internal.encomenda.entity.FormaPagamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PagamentoRequest(
        @NotNull @Positive BigDecimal valor,
        @NotNull FormaPagamento forma,
        @NotNull Long recebidoPorId) {
}
