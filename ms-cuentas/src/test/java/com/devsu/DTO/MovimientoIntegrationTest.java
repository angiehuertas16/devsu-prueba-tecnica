package com.devsu.DTO;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.entity.Cuenta;
import com.devsu.entity.Movimiento;
import com.devsu.enums.TipoMovimiento;
import com.devsu.repository.CuentaRepository;
import com.devsu.service.MovimientoService;

@SpringBootTest
@Transactional
class MovimientoIntegrationTest {

    @Autowired
    private MovimientoService movimientoService;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Test
    void registrarDepositoYActualizarSaldo() {

        String numeroCuenta = "478758";

        Map<String, Object> cuentaActual =
                cuentaRepository
                        .consultarCuentaPorNumero(numeroCuenta)
                        .orElseThrow();

        BigDecimal saldoAnterior =
                (BigDecimal) cuentaActual.get("saldoDisponible");

        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(numeroCuenta);

        Movimiento movimiento = new Movimiento();
        movimiento.setCuenta(cuenta);
        movimiento.setTipoMovimiento(TipoMovimiento.DEPOSITO);
        movimiento.setValor(new BigDecimal("100.00"));

        ResponseEntity<Map<String, Object>> respuesta =
                movimientoService.guardarMovimiento(movimiento);

        assertEquals(HttpStatus.CREATED,
                respuesta.getStatusCode());

        Map<String, Object> cuentaActualizada =
                cuentaRepository
                        .consultarCuentaPorNumero(numeroCuenta)
                        .orElseThrow();

        BigDecimal saldoActual =
                (BigDecimal) cuentaActualizada.get("saldoDisponible");

        BigDecimal saldoEsperado =
                saldoAnterior.add(new BigDecimal("100.00"));

        assertEquals(0, saldoEsperado.compareTo(saldoActual));

        assertNotNull(movimiento.getMovimientoId());
    }
}