package com.devsu.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.devsu.enums.TipoMovimiento;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MovimientoResponseDTO {

    private Long movimientoId;
    private String numeroCuenta;
    private LocalDateTime fecha;
    private TipoMovimiento tipoMovimiento;
    private BigDecimal valor;
    private BigDecimal saldo;
}