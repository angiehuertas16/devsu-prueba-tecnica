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
import com.devsu.dto.CuentaResponseDTO;
import com.devsu.entity.Cuenta;
import com.devsu.enums.TipoCuenta;
import com.devsu.mapper.CuentaMapper;
import com.devsu.repository.ClienteReferenciaRepository;
import com.devsu.repository.CuentaRepository;
import com.devsu.serviceImpl.CuentaServiceImpl;

@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private ClienteReferenciaRepository clienteReferenciaRepository;

    @Mock
    private CuentaMapper cuentaMapper;

    @InjectMocks
    private CuentaServiceImpl cuentaService;

    private Cuenta cuenta;

    private CuentaResponseDTO cuentaResponse;

    @BeforeEach
    void setUp() {

        cuenta = new Cuenta();
        cuenta.setNumeroCuenta("478758");
        cuenta.setTipoCuenta(TipoCuenta.AHORROS);
        cuenta.setSaldoInicial(new BigDecimal("2000.00"));
        cuenta.setEstado(true);
        cuenta.setClienteId(2L);

        cuentaResponse = CuentaResponseDTO.builder()
                .numeroCuenta("478758")
                .tipoCuenta(TipoCuenta.AHORROS)
                .saldoInicial(new BigDecimal("2000.00"))
                .saldoDisponible(new BigDecimal("2000.00"))
                .estado(true)
                .build();
    }

    @Test
    void guardarCuentaExitosamente() {

        when(cuentaRepository.existeCuenta("478758"))
                .thenReturn(false);

        when(clienteReferenciaRepository.existeClienteActivo(2L))
                .thenReturn(true);

        when(cuentaRepository.save(cuenta))
                .thenReturn(cuenta);

        when(cuentaMapper.toResponse(cuenta))
                .thenReturn(cuentaResponse);

        ResponseEntity<Map<String, Object>> respuesta =
                cuentaService.guardarCuenta(cuenta);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(201, respuesta.getBody().get("codigo"));
        assertEquals(cuentaResponse, respuesta.getBody().get("data"));

        assertEquals(new BigDecimal("2000.00"),
                cuenta.getSaldoDisponible());

        verify(cuentaRepository).save(cuenta);
    }

    @Test
    void guardarCuentaDuplicada() {

        when(cuentaRepository.existeCuenta("478758"))
                .thenReturn(true);

        CustomException exception = assertThrows(
                CustomException.class,
                () -> cuentaService.guardarCuenta(cuenta));

        assertEquals(TipoError.CUENTA_DUPLICADA,
                exception.getTipoError());

        verify(cuentaRepository, never()).save(any());
    }

    @Test
    void guardarCuentaClienteNoEncontrado() {

        when(cuentaRepository.existeCuenta("478758"))
                .thenReturn(false);

        when(clienteReferenciaRepository.existeClienteActivo(2L))
                .thenReturn(false);

        CustomException exception = assertThrows(
                CustomException.class,
                () -> cuentaService.guardarCuenta(cuenta));

        assertEquals(TipoError.CLIENTE_NO_ENCONTRADO,
                exception.getTipoError());

        verify(cuentaRepository, never()).save(any());
    }

    @Test
    void guardarCuentaSaldoInicialNegativo() {

        cuenta.setSaldoInicial(new BigDecimal("-100.00"));

        CustomException exception = assertThrows(
                CustomException.class,
                () -> cuentaService.guardarCuenta(cuenta));

        assertEquals(TipoError.VALOR_INVALIDO,
                exception.getTipoError());

        verify(cuentaRepository, never()).save(any());
    }

    @Test
    void consultarCuentaExitosamente() {

        Map<String, Object> datos = Map.of(
                "numeroCuenta", "478758",
                "tipoCuenta", "AHORROS",
                "saldoInicial", new BigDecimal("2000.00"),
                "saldoDisponible", new BigDecimal("2000.00"),
                "estado", true);

        when(cuentaRepository.consultarCuentaPorNumero("478758"))
                .thenReturn(Optional.of(datos));

        when(cuentaMapper.toResponse(datos))
                .thenReturn(cuentaResponse);

        ResponseEntity<Map<String, Object>> respuesta =
                cuentaService.consultarCuenta("478758");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(cuentaResponse, respuesta.getBody().get("data"));
    }

    @Test
    void consultarCuentaNoEncontrada() {

        when(cuentaRepository.consultarCuentaPorNumero("478758"))
                .thenReturn(Optional.empty());

        CustomException exception = assertThrows(
                CustomException.class,
                () -> cuentaService.consultarCuenta("478758"));

        assertEquals(TipoError.CUENTA_NO_ENCONTRADA,
                exception.getTipoError());
    }

    @Test
    void consultarTodasLasCuentas() {

        Map<String, Object> datos = Map.of(
                "numeroCuenta", "478758");

        when(cuentaRepository.consultarCuentas())
                .thenReturn(List.of(datos));

        when(cuentaMapper.toResponse(datos))
                .thenReturn(cuentaResponse);

        ResponseEntity<Map<String, Object>> respuesta =
                cuentaService.consultarCuentas();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        assertEquals(List.of(cuentaResponse),
                respuesta.getBody().get("data"));
    }

    @Test
    void actualizarCuentaExitosamente() {

        cuenta.setTipoCuenta(TipoCuenta.CORRIENTE);

        Map<String, Object> datos = Map.of(
                "cuentaId", 1L,
                "clienteId", 2L,
                "saldoInicial", new BigDecimal("2000.00"));

        Map<String, Object> cuentaBloqueada = Map.of(
                "cuentaId", 1L,
                "saldoDisponible", new BigDecimal("2225.00"),
                "estado", true);

        when(cuentaRepository.consultarCuentaPorNumero("478758"))
                .thenReturn(Optional.of(datos));

        when(cuentaRepository.bloquearCuenta(1L))
                .thenReturn(Optional.of(cuentaBloqueada));

        when(cuentaRepository.save(cuenta))
                .thenReturn(cuenta);

        when(cuentaMapper.toResponse(cuenta))
                .thenReturn(cuentaResponse);

        ResponseEntity<Map<String, Object>> respuesta =
                cuentaService.actualizarCuenta(cuenta);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        assertEquals(1L, cuenta.getCuentaId());
        assertEquals(2L, cuenta.getClienteId());

        assertEquals(new BigDecimal("2225.00"),
                cuenta.getSaldoDisponible());

        verify(cuentaRepository).save(cuenta);
    }
}