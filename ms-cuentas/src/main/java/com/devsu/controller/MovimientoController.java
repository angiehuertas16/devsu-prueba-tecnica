package com.devsu.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsu.entity.Cuenta;
import com.devsu.entity.Movimiento;
import com.devsu.service.MovimientoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoService movimientoService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> guardarMovimiento(
            @RequestBody Movimiento movimiento) {

        return movimientoService.guardarMovimiento(movimiento);
    }

    @PostMapping("/consultar")
    public ResponseEntity<Map<String, Object>> consultarMovimiento(
            @RequestBody Movimiento movimiento) {

        return movimientoService.consultarMovimiento(
                movimiento.getMovimientoId());
    }

    @PostMapping("/cuenta")
    public ResponseEntity<Map<String, Object>> consultarMovimientosPorCuenta(
            @RequestBody Cuenta cuenta) {

        return movimientoService.consultarMovimientosPorCuenta(
                cuenta.getNumeroCuenta());
    }

    @PutMapping
    public ResponseEntity<Map<String, Object>> actualizarMovimiento(
            @RequestBody Movimiento movimiento) {

        return movimientoService.actualizarMovimiento(movimiento);
    }
}