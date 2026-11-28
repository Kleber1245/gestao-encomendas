package br.com.encomendas.internal.cliente.dto;

import br.com.encomendas.internal.cliente.entity.TipoCliente;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarClienteRequest(
        @NotBlank @Size(max = 120) String nome,
        @Size(max = 20) String telefone,
        @Size(max = 120) String email,
        @Size(max = 18) String documento,
        @NotNull TipoCliente tipo) {
}
