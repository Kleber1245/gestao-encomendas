package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CancelarEncomendaRequest(
        @NotBlank @Size(max = 500) String motivo,
        @NotNull Long responsavelId) {
}
