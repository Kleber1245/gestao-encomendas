package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ConfigurarEncomendaRequest(
        @NotNull Long produtoId,
        @NotNull @Positive Integer quantidade,
        @Size(max = 1000) String personalizacao,
        @NotNull @FutureOrPresent LocalDate dataEntrega,
        @NotNull @Positive Integer capacidadeMaxima,
        @NotNull Long responsavelId) {
}
