package com.devsu.DTO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.common.enums.TipoError;
import com.devsu.common.exception.CustomException;
import com.devsu.dto.MovimientoResponseDTO;
import com.devsu.entity.Cuenta;
import com.devsu.entity.Movimiento;
import com.devsu.enums.TipoMovimiento;
import com.devsu.mapper.MovimientoMapper;
import com.devsu.repository.CuentaRepository;
import com.devsu.repository.MovimientoRepository;
import com.devsu.serviceImpl.MovimientoServiceImpl;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceImplTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private MovimientoMapper movimientoMapper;

    @InjectMocks
    private MovimientoServiceImpl movimientoService;

    private Movimiento movimiento;

    private Cuenta cuenta;

    @BeforeEach
    void setUp() {

        cuenta = new Cuenta();
        cuenta.setCuentaId(1L);
        cuenta.setNumeroCuenta("478758");
        cuenta.setEstado(true);

        movimiento = new Movimiento();
        movimiento.setCuenta(cuenta);
        movimiento.setTipoMovimiento(TipoMovimiento.DEPOSITO);
        movimiento.setValor(new BigDecimal("600.00"));
    }

    private void simularCuenta(String saldo, boolean estado) {

        when(cuentaRepository.consultarCuentaPorNumero("478758"))
                .thenReturn(Optional.of(Map.of(
                        "cuentaId", 1L)));

        when(cuentaRepository.bloquearCuenta(1L))
                .thenReturn(Optional.of(Map.of(
                        "cuentaId", 1L,
                        "saldoDisponible", new BigDecimal(saldo),
                        "estado", estado)));
    }

    @Test
    void registrarDepositoExitosamente() {

        simularCuenta("2000.00", true);

        when(cuentaRepository.getReferenceById(1L))
                .thenReturn(cuenta);

        when(movimientoRepository.save(movimiento))
                .thenReturn(movimiento);

        ResponseEntity<Map<String, Object>> respuesta =
                movimientoService.guardarMovimiento(movimiento);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());

        assertEquals(new BigDecimal("2600.00"),
                movimiento.getSaldo());

        assertNotNull(movimiento.getFecha());

        verify(movimientoRepository).save(movimiento);

        verify(cuentaRepository).actualizarSaldo(
                1L, new BigDecimal("2600.00"));
    }

    @Test
    void registrarRetiroExitosamente() {

        movimiento.setTipoMovimiento(TipoMovimiento.RETIRO);
        movimiento.setValor(new BigDecimal("-575.00"));

        simularCuenta("2600.00", true);

        when(cuentaRepository.getReferenceById(1L))
                .thenReturn(cuenta);

        when(movimientoRepository.save(movimiento))
                .thenReturn(movimiento);

        ResponseEntity<Map<String, Object>> respuesta =
                movimientoService.guardarMovimiento(movimiento);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());

        assertEquals(new BigDecimal("2025.00"),
                movimiento.getSaldo());

        verify(cuentaRepository).actualizarSaldo(
                1L, new BigDecimal("2025.00"));
    }

    @Test
    void registrarRetiroSaldoInsuficiente() {

        movimiento.setTipoMovimiento(TipoMovimiento.RETIRO);
        movimiento.setValor(new BigDecimal("-5000.00"));

        simularCuenta("2000.00", true);

        CustomException exception = assertThrows(
                CustomException.class,
                () -> movimientoService.guardarMovimiento(movimiento));

        assertEquals(TipoError.SALDO_INSUFICIENTE,
                exception.getTipoError());

        assertEquals("Saldo no disponible",
                exception.getMessage());

        verify(movimientoRepository, never()).save(any());

        verify(cuentaRepository, never())
                .actualizarSaldo(anyLong(), any());
    }

    @Test
    void registrarMovimientoCuentaInactiva() {

        simularCuenta("2000.00", false);

        CustomException exception = assertThrows(
                CustomException.class,
                () -> movimientoService.guardarMovimiento(movimiento));

        assertEquals(TipoError.CUENTA_INACTIVA,
                exception.getTipoError());

        verify(movimientoRepository, never()).save(any());
    }

    @Test
    void registrarMovimientoCuentaNoEncontrada() {

        when(cuentaRepository.consultarCuentaPorNumero("478758"))
                .thenReturn(Optional.empty());

        CustomException exception = assertThrows(
                CustomException.class,
                () -> movimientoService.guardarMovimiento(movimiento));

        assertEquals(TipoError.CUENTA_NO_ENCONTRADA,
                exception.getTipoError());

        verify(movimientoRepository, never()).save(any());
    }

    @Test
    void registrarMovimientoValorCero() {

        movimiento.setValor(BigDecimal.ZERO);

        CustomException exception = assertThrows(
                CustomException.class,
                () -> movimientoService.guardarMovimiento(movimiento));

        assertEquals(TipoError.VALOR_INVALIDO,
                exception.getTipoError());

        verifyNoInteractions(cuentaRepository);
        verifyNoInteractions(movimientoRepository);
    }

    @Test
    void registrarDepositoNegativo() {

        movimiento.setValor(new BigDecimal("-600.00"));

        CustomException exception = assertThrows(
                CustomException.class,
                () -> movimientoService.guardarMovimiento(movimiento));

        assertEquals(TipoError.VALOR_INVALIDO,
                exception.getTipoError());

        verifyNoInteractions(movimientoRepository);
    }

    @Test
    void registrarRetiroPositivo() {

        movimiento.setTipoMovimiento(TipoMovimiento.RETIRO);
        movimiento.setValor(new BigDecimal("600.00"));

        CustomException exception = assertThrows(
                CustomException.class,
                () -> movimientoService.guardarMovimiento(movimiento));

        assertEquals(TipoError.VALOR_INVALIDO,
                exception.getTipoError());

        verifyNoInteractions(movimientoRepository);
    }

    @Test
    void consultarMovimientoExitosamente() {

        Map<String, Object> datos = Map.of(
                "movimientoId", 1L,
                "cuentaId", 1L);

        MovimientoResponseDTO dto =
                MovimientoResponseDTO.builder()
                        .movimientoId(1L)
                        .numeroCuenta("478758")
                        .build();

        when(movimientoRepository.consultarMovimiento(1L))
                .thenReturn(Optional.of(datos));

        when(cuentaRepository.consultarCuenta(1L))
                .thenReturn(Optional.of(Map.of(
                        "numeroCuenta", "478758")));

        when(movimientoMapper.toResponse(datos, "478758"))
                .thenReturn(dto);

        ResponseEntity<Map<String, Object>> respuesta =
                movimientoService.consultarMovimiento(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(dto, respuesta.getBody().get("data"));
    }

    @Test
    void consultarMovimientoNoEncontrado() {

        when(movimientoRepository.consultarMovimiento(1L))
                .thenReturn(Optional.empty());

        CustomException exception = assertThrows(
                CustomException.class,
                () -> movimientoService.consultarMovimiento(1L));

        assertEquals(TipoError.MOVIMIENTO_NO_ENCONTRADO,
                exception.getTipoError());
    }

    @Test
    void actualizarMovimientoRecalculaSaldos() {

        movimiento.setMovimientoId(1L);
        movimiento.setValor(new BigDecimal("800.00"));

        Map<String, Object> deposito = Map.of(
                "movimientoId", 1L,
                "cuentaId", 1L,
                "valor", new BigDecimal("600.00"));

        Map<String, Object> retiro = Map.of(
                "movimientoId", 2L,
                "cuentaId", 1L,
                "valor", new BigDecimal("-575.00"));

        when(movimientoRepository.consultarMovimiento(1L))
                .thenReturn(Optional.of(deposito));

        when(cuentaRepository.bloquearCuenta(1L))
                .thenReturn(Optional.of(Map.of(
                        "estado", true,
                        "saldoDisponible", new BigDecimal("2025.00"))));

        when(cuentaRepository.consultarCuenta(1L))
                .thenReturn(Optional.of(Map.of(
                        "numeroCuenta", "478758",
                        "saldoInicial", new BigDecimal("2000.00"))));

        when(movimientoRepository.consultarMovimientosPorCuenta(1L))
                .thenReturn(List.of(deposito, retiro));

        ResponseEntity<Map<String, Object>> respuesta =
                movimientoService.actualizarMovimiento(movimiento);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        verify(movimientoRepository).actualizarMovimiento(
                1L,
                "DEPOSITO",
                new BigDecimal("800.00"),
                new BigDecimal("2800.00"));

        verify(movimientoRepository).actualizarSaldoMovimiento(
                2L, new BigDecimal("2225.00"));

        verify(cuentaRepository).actualizarSaldo(
                1L, new BigDecimal("2225.00"));
    }
}