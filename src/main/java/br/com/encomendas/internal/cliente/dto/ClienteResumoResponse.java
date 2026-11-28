package br.com.encomendas.internal.cliente.dto;

import br.com.encomendas.internal.cliente.entity.TipoCliente;
import java.time.LocalDateTime;

public record ClienteResumoResponse(
        Long id,
        String nome,
        String telefone,
        String email,
        String documento,
        TipoCliente tipo,
        LocalDateTime dataCadastro) {
}
