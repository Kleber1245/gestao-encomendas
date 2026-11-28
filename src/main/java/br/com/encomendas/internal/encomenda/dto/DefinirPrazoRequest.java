package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record DefinirPrazoRequest(
        @NotNull @FutureOrPresent LocalDate dataEntrega,
        @Positive Long capacidadeMaxima,
        @NotNull Long responsavelId) {

    public DefinirPrazoRequest {
        if (capacidadeMaxima == null) {
            capacidadeMaxima = 100L;
        }
    }
}
