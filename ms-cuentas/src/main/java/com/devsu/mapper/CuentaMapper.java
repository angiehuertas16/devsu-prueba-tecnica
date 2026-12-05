package com.devsu.mapper;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.devsu.dto.CuentaResponseDTO;
import com.devsu.entity.Cuenta;
import com.devsu.enums.TipoCuenta;

@Component
public class CuentaMapper {

    public CuentaResponseDTO toResponse(Cuenta cuenta) {

        return CuentaResponseDTO.builder()
                .numeroCuenta(cuenta.getNumeroCuenta())
                .tipoCuenta(cuenta.getTipoCuenta())
                .saldoInicial(cuenta.getSaldoInicial())
                .saldoDisponible(cuenta.getSaldoDisponible())
                .estado(cuenta.getEstado())
                .build();
    }

    public CuentaResponseDTO toResponse(Map<String, Object> cuenta) {

        return CuentaResponseDTO.builder()
                .numeroCuenta((String) cuenta.get("numeroCuenta"))
                .tipoCuenta(TipoCuenta.valueOf(
                        (String) cuenta.get("tipoCuenta")))
                .saldoInicial((BigDecimal) cuenta.get("saldoInicial"))
                .saldoDisponible((BigDecimal) cuenta.get("saldoDisponible"))
                .estado((Boolean) cuenta.get("estado"))
                .build();
    }
}