package com.devsu.service;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.devsu.entity.Movimiento;

public interface MovimientoService {

    ResponseEntity<Map<String, Object>> guardarMovimiento(
            Movimiento movimiento);

    ResponseEntity<Map<String, Object>> consultarMovimiento(
            Long movimientoId);

    ResponseEntity<Map<String, Object>> consultarMovimientosPorCuenta(
            String numeroCuenta);

    ResponseEntity<Map<String, Object>> actualizarMovimiento(
            Movimiento movimiento);
}