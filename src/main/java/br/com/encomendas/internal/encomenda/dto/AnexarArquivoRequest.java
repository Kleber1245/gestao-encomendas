package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AnexarArquivoRequest(
        @NotBlank @Size(max = 120) String nomeArquivo,
        @NotBlank @Size(max = 1000) String url,
        @NotNull Long responsavelId) {
}
