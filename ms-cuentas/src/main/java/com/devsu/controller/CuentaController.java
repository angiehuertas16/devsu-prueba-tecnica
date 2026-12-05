package com.devsu.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.devsu.entity.Cuenta;
import com.devsu.service.CuentaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> guardarCuenta(
            @RequestBody Cuenta cuenta) {

        return cuentaService.guardarCuenta(cuenta);
    }

    @PostMapping("/consultar")
    public ResponseEntity<Map<String, Object>> consultarCuenta(
            @RequestBody Cuenta cuenta) {

        return cuentaService.consultarCuenta(
                cuenta.getNumeroCuenta());
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> consultarCuentas() {

        return cuentaService.consultarCuentas();
    }

    @PutMapping
    public ResponseEntity<Map<String, Object>> actualizarCuenta(
            @RequestBody Cuenta cuenta) {

        return cuentaService.actualizarCuenta(cuenta);
    }
}