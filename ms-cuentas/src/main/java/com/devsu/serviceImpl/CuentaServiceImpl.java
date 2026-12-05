package com.devsu.serviceImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.common.enums.TipoError;
import com.devsu.common.exception.CustomException;
import com.devsu.dto.CuentaResponseDTO;
import com.devsu.entity.Cuenta;
import com.devsu.mapper.CuentaMapper;
import com.devsu.repository.CuentaRepository;
import com.devsu.service.CuentaService;

import lombok.RequiredArgsConstructor;

import com.devsu.repository.ClienteReferenciaRepository;

@Service
@RequiredArgsConstructor
public class CuentaServiceImpl implements CuentaService {

	private final CuentaRepository cuentaRepository;
	private final CuentaMapper cuentaMapper;

	private final ClienteReferenciaRepository clienteReferenciaRepository;

	@Override
	@Transactional
	public ResponseEntity<Map<String, Object>> guardarCuenta(Cuenta cuenta) {

		validarCuenta(cuenta);

		if (cuentaRepository.existeCuenta(cuenta.getNumeroCuenta())) {
			throw new CustomException(TipoError.CUENTA_DUPLICADA);
		}

		if (cuenta.getSaldoInicial() == null || cuenta.getSaldoInicial().signum() < 0 || cuenta.getClienteId() == null
				|| cuenta.getClienteId() <= 0) {

			throw new CustomException(TipoError.VALOR_INVALIDO);
		}

		BigDecimal saldoInicial = validarMonto(cuenta.getSaldoInicial());

		// Validar cliente mediante referencia local
		// sincronizada por RabbitMQ.
		if (!clienteReferenciaRepository.existeClienteActivo(cuenta.getClienteId())) {

			throw new CustomException(TipoError.CLIENTE_NO_ENCONTRADO);
		}

		cuenta.setCuentaId(null);

		cuenta.setSaldoInicial(saldoInicial);

		cuenta.setSaldoDisponible(saldoInicial);

		Cuenta cuentaGuardada = cuentaRepository.save(cuenta);

		Map<String, Object> map = new HashMap<>();

		map.put("codigo", 201);

		map.put("mensaje", "Cuenta creada correctamente");

		map.put("data", cuentaMapper.toResponse(cuentaGuardada));

		return new ResponseEntity<>(map, HttpStatus.CREATED);
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntity<Map<String, Object>> consultarCuenta(String numeroCuenta) {

		Map<String, Object> cuenta = cuentaRepository.consultarCuentaPorNumero(numeroCuenta)
				.orElseThrow(() -> new CustomException(TipoError.CUENTA_NO_ENCONTRADA));

		Map<String, Object> map = new HashMap<>();

		map.put("codigo", 200);
		map.put("mensaje", "Cuenta consultada correctamente");
		map.put("data", cuentaMapper.toResponse(cuenta));

		return new ResponseEntity<>(map, HttpStatus.OK);
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntity<Map<String, Object>> consultarCuentas() {

		List<CuentaResponseDTO> cuentas = cuentaRepository.consultarCuentas().stream().map(cuentaMapper::toResponse)
				.toList();

		Map<String, Object> map = new HashMap<>();

		map.put("codigo", 200);
		map.put("mensaje", "Cuentas consultadas correctamente");
		map.put("data", cuentas);

		return new ResponseEntity<>(map, HttpStatus.OK);
	}

	@Override
	@Transactional
	public ResponseEntity<Map<String, Object>> actualizarCuenta(Cuenta cuenta) {

		validarCuenta(cuenta);

		Map<String, Object> cuentaActual = cuentaRepository.consultarCuentaPorNumero(cuenta.getNumeroCuenta())
				.orElseThrow(() -> new CustomException(TipoError.CUENTA_NO_ENCONTRADA));

		Long cuentaId = ((Number) cuentaActual.get("cuentaId")).longValue();

		// Bloqueamos la cuenta para evitar modificarla
		// mientras se está registrando un movimiento.

		Map<String, Object> cuentaBloqueada = cuentaRepository.bloquearCuenta(cuentaId)
				.orElseThrow(() -> new CustomException(TipoError.CUENTA_NO_ENCONTRADA));

		cuenta.setCuentaId(cuentaId);

		cuenta.setClienteId(((Number) cuentaActual.get("clienteId")).longValue());

		cuenta.setSaldoInicial((BigDecimal) cuentaActual.get("saldoInicial"));

		cuenta.setSaldoDisponible((BigDecimal) cuentaBloqueada.get("saldoDisponible"));

		Cuenta cuentaActualizada = cuentaRepository.save(cuenta);

		Map<String, Object> map = new HashMap<>();

		map.put("codigo", 200);
		map.put("mensaje", "Cuenta actualizada correctamente");
		map.put("data", cuentaMapper.toResponse(cuentaActualizada));

		return new ResponseEntity<>(map, HttpStatus.OK);
	}

	private void validarCuenta(Cuenta cuenta) {
		if (cuenta.getNumeroCuenta() == null || cuenta.getNumeroCuenta().isBlank()
				|| cuenta.getNumeroCuenta().length() > 30 || cuenta.getTipoCuenta() == null
				|| cuenta.getEstado() == null) {
			throw new CustomException(TipoError.VALOR_INVALIDO);
		}
	}

	private BigDecimal validarMonto(BigDecimal monto) {

		try {
			BigDecimal valor = monto.setScale(2, RoundingMode.UNNECESSARY);
			if (valor.precision() > 19) {
				throw new CustomException(TipoError.VALOR_FUERA_DE_RANGO);
			}
			return valor;
		} catch (ArithmeticException e) {
			throw new CustomException(TipoError.VALOR_INVALIDO);
		}
	}
}