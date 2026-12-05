package com.devsu.mapper;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.devsu.dto.MovimientoResponseDTO;
import com.devsu.entity.Movimiento;
import com.devsu.enums.TipoMovimiento;

@Component
public class MovimientoMapper {

    public MovimientoResponseDTO toResponse(
            Movimiento movimiento) {

        return MovimientoResponseDTO.builder()
                .movimientoId(movimiento.getMovimientoId())
                .numeroCuenta(
                        movimiento.getCuenta().getNumeroCuenta())
                .fecha(movimiento.getFecha())
                .tipoMovimiento(movimiento.getTipoMovimiento())
                .valor(movimiento.getValor())
                .saldo(movimiento.getSaldo())
                .build();
    }

    public MovimientoResponseDTO toResponse(
            Map<String, Object> movimiento,
            String numeroCuenta) {

        Object fecha = movimiento.get("fecha");

        LocalDateTime fechaMovimiento =
                fecha instanceof Timestamp timestamp
                        ? timestamp.toLocalDateTime()
                        : (LocalDateTime) fecha;

        return MovimientoResponseDTO.builder()
                .movimientoId(((Number)
                        movimiento.get("movimientoId")).longValue())
                .numeroCuenta(numeroCuenta)
                .fecha(fechaMovimiento)
                .tipoMovimiento(TipoMovimiento.valueOf(
                        (String) movimiento.get("tipoMovimiento")))
                .valor((BigDecimal) movimiento.get("valor"))
                .saldo((BigDecimal) movimiento.get("saldo"))
                .build();
    }
}