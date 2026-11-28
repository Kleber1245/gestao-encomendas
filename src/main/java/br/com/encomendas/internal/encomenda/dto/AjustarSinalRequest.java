package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AjustarSinalRequest(
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal percentual,
        @NotNull Long responsavelId) {
}
