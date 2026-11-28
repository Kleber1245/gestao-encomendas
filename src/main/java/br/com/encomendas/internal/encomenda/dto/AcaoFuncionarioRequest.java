package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotNull;

public record AcaoFuncionarioRequest(@NotNull Long funcionarioId) {
}
