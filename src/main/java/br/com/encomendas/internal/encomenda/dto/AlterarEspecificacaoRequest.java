package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AlterarEspecificacaoRequest(
        @NotBlank @Size(max = 1000) String especificacao,
        @NotNull Long responsavelId) {
}
