package com.devsu.serviceImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.common.enums.TipoError;
import com.devsu.common.exception.CustomException;
import com.devsu.dto.MovimientoResponseDTO;
import com.devsu.entity.Cuenta;
import com.devsu.entity.Movimiento;
import com.devsu.enums.TipoMovimiento;
import com.devsu.mapper.MovimientoMapper;
import com.devsu.repository.CuentaRepository;
import com.devsu.repository.MovimientoRepository;
import com.devsu.service.MovimientoService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;
    private final MovimientoMapper movimientoMapper;

    @Override
    @Transactional
    public ResponseEntity<Map<String, Object>> guardarMovimiento(
            Movimiento movimiento) {

        BigDecimal valor = validarValor(movimiento);

        if (movimiento.getCuenta() == null
                || movimiento.getCuenta().getNumeroCuenta() == null
                || movimiento.getCuenta().getNumeroCuenta().isBlank()) {

            throw new CustomException(
                    TipoError.VALOR_INVALIDO);
        }

        String numeroCuenta =
                movimiento.getCuenta().getNumeroCuenta();

        Map<String, Object> cuenta = cuentaRepository
                .consultarCuentaPorNumero(numeroCuenta)
                .orElseThrow(() -> new CustomException(
                        TipoError.CUENTA_NO_ENCONTRADA));

        Long cuentaId = ((Number)
                cuenta.get("cuentaId")).longValue();

        Map<String, Object> cuentaBloqueada =
                bloquearCuentaActiva(cuentaId);

        BigDecimal saldoDisponible = (BigDecimal)
                cuentaBloqueada.get("saldoDisponible");

        BigDecimal nuevoSaldo = calcularSaldo(
                saldoDisponible, valor);

        Cuenta referencia = cuentaRepository
                .getReferenceById(cuentaId);

        movimiento.setMovimientoId(null);
        movimiento.setCuenta(referencia);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setValor(valor);
        movimiento.setSaldo(nuevoSaldo);

        Movimiento movimientoGuardado =
                movimientoRepository.save(movimiento);

        cuentaRepository.actualizarSaldo(
                cuentaId, nuevoSaldo);

        Map<String, Object> map = new HashMap<>();

        map.put("codigo", 201);
        map.put("mensaje", "Movimiento registrado correctamente");
        map.put("data",
                movimientoMapper.toResponse(movimientoGuardado));

        return new ResponseEntity<>(map, HttpStatus.CREATED);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> consultarMovimiento(
            Long movimientoId) {

        Map<String, Object> movimiento = movimientoRepository
                .consultarMovimiento(movimientoId)
                .orElseThrow(() -> new CustomException(
                        TipoError.MOVIMIENTO_NO_ENCONTRADO));

        Long cuentaId = ((Number)
                movimiento.get("cuentaId")).longValue();

        Map<String, Object> cuenta = cuentaRepository
                .consultarCuenta(cuentaId)
                .orElseThrow(() -> new CustomException(
                        TipoError.CUENTA_NO_ENCONTRADA));

        String numeroCuenta =
                (String) cuenta.get("numeroCuenta");

        Map<String, Object> map = new HashMap<>();

        map.put("codigo", 200);
        map.put("mensaje", "Movimiento consultado correctamente");
        map.put("data", movimientoMapper.toResponse(
                movimiento, numeroCuenta));

        return new ResponseEntity<>(map, HttpStatus.OK);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>>
            consultarMovimientosPorCuenta(String numeroCuenta) {

        Map<String, Object> cuenta = cuentaRepository
                .consultarCuentaPorNumero(numeroCuenta)
                .orElseThrow(() -> new CustomException(
                        TipoError.CUENTA_NO_ENCONTRADA));

        Long cuentaId = ((Number)
                cuenta.get("cuentaId")).longValue();

        List<MovimientoResponseDTO> movimientos =
                movimientoRepository
                        .consultarMovimientosPorCuenta(cuentaId)
                        .stream()
                        .map(movimiento -> movimientoMapper
                                .toResponse(movimiento, numeroCuenta))
                        .toList();

        Map<String, Object> map = new HashMap<>();

        map.put("codigo", 200);
        map.put("mensaje", "Movimientos consultados correctamente");
        map.put("data", movimientos);

        return new ResponseEntity<>(map, HttpStatus.OK);
    }

    @Override
    @Transactional
    public ResponseEntity<Map<String, Object>> actualizarMovimiento(
            Movimiento movimiento) {

        if (movimiento.getMovimientoId() == null) {

            throw new CustomException(
                    TipoError.VALOR_INVALIDO);
        }

        BigDecimal nuevoValor = validarValor(movimiento);

        Long movimientoId = movimiento.getMovimientoId();

        Map<String, Object> movimientoActual =
                movimientoRepository
                        .consultarMovimiento(movimientoId)
                        .orElseThrow(() -> new CustomException(
                                TipoError.MOVIMIENTO_NO_ENCONTRADO));

        Long cuentaId = ((Number)
                movimientoActual.get("cuentaId")).longValue();

        bloquearCuentaActiva(cuentaId);

        Map<String, Object> cuenta = cuentaRepository
                .consultarCuenta(cuentaId)
                .orElseThrow(() -> new CustomException(
                        TipoError.CUENTA_NO_ENCONTRADA));

        List<Map<String, Object>> movimientos =
                movimientoRepository
                        .consultarMovimientosPorCuenta(cuentaId);

        BigDecimal saldo = (BigDecimal)
                cuenta.get("saldoInicial");

        boolean recalcular = false;

        for (Map<String, Object> registro : movimientos) {

            Long id = ((Number)
                    registro.get("movimientoId")).longValue();

            if (id.equals(movimientoId)) {

                saldo = calcularSaldo(saldo, nuevoValor);

                movimientoRepository.actualizarMovimiento(
                        movimientoId,
                        movimiento.getTipoMovimiento().name(),
                        nuevoValor,
                        saldo);

                recalcular = true;

            } else {

                BigDecimal valor = (BigDecimal)
                        registro.get("valor");

                saldo = calcularSaldo(saldo, valor);

                if (recalcular) {

                    movimientoRepository.actualizarSaldoMovimiento(
                            id, saldo);
                }
            }
        }

        if (!recalcular) {

            throw new CustomException(
                    TipoError.MOVIMIENTO_NO_ENCONTRADO);
        }

        cuentaRepository.actualizarSaldo(cuentaId, saldo);

        Map<String, Object> actualizado =
                movimientoRepository
                        .consultarMovimiento(movimientoId)
                        .orElseThrow(() -> new CustomException(
                                TipoError.MOVIMIENTO_NO_ENCONTRADO));

        Map<String, Object> map = new HashMap<>();

        map.put("codigo", 200);
        map.put("mensaje", "Movimiento actualizado correctamente");
        map.put("data", movimientoMapper.toResponse(
                actualizado,
                (String) cuenta.get("numeroCuenta")));

        return new ResponseEntity<>(map, HttpStatus.OK);
    }

    private Map<String, Object> bloquearCuentaActiva(
            Long cuentaId) {

        Map<String, Object> cuenta = cuentaRepository
                .bloquearCuenta(cuentaId)
                .orElseThrow(() -> new CustomException(
                        TipoError.CUENTA_NO_ENCONTRADA));

        if (!Boolean.TRUE.equals(cuenta.get("estado"))) {

            throw new CustomException(
                    TipoError.CUENTA_INACTIVA);
        }

        return cuenta;
    }

    private BigDecimal validarValor(Movimiento movimiento) {

        BigDecimal valor = movimiento.getValor();

        if (valor == null
                || valor.signum() == 0
                || movimiento.getTipoMovimiento() == null) {

            throw new CustomException(
                    TipoError.VALOR_INVALIDO);
        }

        valor = validarMonto(valor);

        if (movimiento.getTipoMovimiento()
                == TipoMovimiento.DEPOSITO
                && valor.signum() < 0) {

            throw new CustomException(
                    TipoError.VALOR_INVALIDO);
        }

        if (movimiento.getTipoMovimiento()
                == TipoMovimiento.RETIRO
                && valor.signum() > 0) {

            throw new CustomException(
                    TipoError.VALOR_INVALIDO);
        }

        return valor;
    }

    private BigDecimal calcularSaldo(
            BigDecimal saldo, BigDecimal valor) {

        BigDecimal nuevoSaldo = saldo.add(valor);

        if (nuevoSaldo.signum() < 0) {

            throw new CustomException(
                    TipoError.SALDO_INSUFICIENTE);
        }

        return validarMonto(nuevoSaldo);
    }

    private BigDecimal validarMonto(BigDecimal monto) {

        try {

            BigDecimal valor = monto.setScale(
                    2, RoundingMode.UNNECESSARY);

            if (valor.precision() > 19) {

                throw new CustomException(
                        TipoError.VALOR_FUERA_DE_RANGO);
            }

            return valor;

        } catch (ArithmeticException e) {

            throw new CustomException(
                    TipoError.VALOR_INVALIDO);
        }
    }
}