package br.com.encomendas.internal.encomenda.dto;

import br.com.encomendas.internal.encomenda.entity.CanalAtendimento;
import br.com.encomendas.internal.encomenda.entity.Ocasiao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarEncomendaRequest(
        @NotNull Long clienteId,
        @NotNull Long atendenteId,
        @NotNull CanalAtendimento canalOrigem,
        @NotNull Ocasiao ocasiao,
        @NotBlank @Size(max = 1000) String especificacaoInicial) {
}
