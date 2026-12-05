package com.devsu.service;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.devsu.entity.Cuenta;

public interface CuentaService {

    ResponseEntity<Map<String, Object>> guardarCuenta(
            Cuenta cuenta);

    ResponseEntity<Map<String, Object>> consultarCuenta(
            String numeroCuenta);

    ResponseEntity<Map<String, Object>> consultarCuentas();

    ResponseEntity<Map<String, Object>> actualizarCuenta(
            Cuenta cuenta);
}