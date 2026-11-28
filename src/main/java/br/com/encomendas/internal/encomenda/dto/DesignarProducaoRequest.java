package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotNull;

public record DesignarProducaoRequest(
        @NotNull Long operadorId,
        @NotNull Long responsavelId) {
}
