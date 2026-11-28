package br.com.encomendas.internal.cliente.dto;

import jakarta.validation.constraints.Size;

public record AtualizarContatoRequest(
        @Size(max = 20) String telefone,
        @Size(max = 120) String email) {
}
