package br.com.encomendas.internal.encomenda.dto;

import br.com.encomendas.internal.encomenda.entity.StatusEncomenda;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record EncomendaResumoResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        StatusEncomenda status,
        LocalDate dataEntregaPrevista,
        int pontosReservados,
        BigDecimal valorTotal,
        BigDecimal totalPago,
        BigDecimal saldoPendente,
        int quantidadeItens,
        LocalDateTime dataCriacao) {
}
