package com.devsu.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.devsu.entity.Movimiento;

public interface MovimientoRepository
        extends JpaRepository<Movimiento, Long> {
	

    @Query(value = """
            SELECT
                movimiento_id AS "movimientoId",
                cuenta_id AS "cuentaId",
                fecha,
                tipo_movimiento AS "tipoMovimiento",
                valor,
                saldo
            FROM cuentas.movimiento
            WHERE movimiento_id = :movimientoId
            """, nativeQuery = true)
    Optional<Map<String, Object>> consultarMovimiento(
            @Param("movimientoId") Long movimientoId);


    @Query(value = """
            SELECT
                movimiento_id AS "movimientoId",
                cuenta_id AS "cuentaId",
                fecha,
                tipo_movimiento AS "tipoMovimiento",
                valor,
                saldo
            FROM cuentas.movimiento
            ORDER BY fecha DESC, movimiento_id DESC
            """, nativeQuery = true)
    List<Map<String, Object>> consultarMovimientos();


    @Query(value = """
            SELECT
                movimiento_id AS "movimientoId",
                cuenta_id AS "cuentaId",
                fecha,
                tipo_movimiento AS "tipoMovimiento",
                valor,
                saldo
            FROM cuentas.movimiento
            WHERE cuenta_id = :cuentaId
            ORDER BY fecha ASC, movimiento_id ASC
            """, nativeQuery = true)
    List<Map<String, Object>> consultarMovimientosPorCuenta(
            @Param("cuentaId") Long cuentaId);


    @Query(value = """
            SELECT
                movimiento_id AS "movimientoId",
                cuenta_id AS "cuentaId",
                fecha,
                tipo_movimiento AS "tipoMovimiento",
                valor,
                saldo
            FROM cuentas.movimiento
            WHERE cuenta_id = :cuentaId
            ORDER BY fecha DESC, movimiento_id DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<Map<String, Object>> consultarUltimoMovimiento(
            @Param("cuentaId") Long cuentaId);


    @Modifying
    @Query(value = """
            UPDATE cuentas.movimiento
            SET tipo_movimiento = :tipoMovimiento,
                valor = :valor,
                saldo = :saldo
            WHERE movimiento_id = :movimientoId
            """, nativeQuery = true)
    int actualizarMovimiento(
            @Param("movimientoId") Long movimientoId,
            @Param("tipoMovimiento") String tipoMovimiento,
            @Param("valor") BigDecimal valor,
            @Param("saldo") BigDecimal saldo);


    @Modifying
    @Query(value = """
            UPDATE cuentas.movimiento
            SET saldo = :saldo
            WHERE movimiento_id = :movimientoId
            """, nativeQuery = true)
    int actualizarSaldoMovimiento(
            @Param("movimientoId") Long movimientoId,
            @Param("saldo") BigDecimal saldo);


            
    @Query(value = """
    	    SELECT
    	        cr.nombre AS "cliente",
    	        c.numero_cuenta AS "numeroCuenta",
    	        c.tipo_cuenta AS "tipoCuenta",
    	        c.saldo_inicial AS "saldoInicial",
    	        c.estado AS "estado",
    	        m.fecha AS "fecha",
    	        m.tipo_movimiento AS "tipoMovimiento",
    	        m.valor AS "movimiento",
    	        m.saldo AS "saldoMovimiento",
    	        c.saldo_disponible AS "saldoDisponible"
    	    FROM cuentas.cliente_referencia cr
    	    INNER JOIN cuentas.cuenta c
    	        ON c.cliente_id = cr.cliente_id
    	    LEFT JOIN cuentas.movimiento m
    	        ON m.cuenta_id = c.cuenta_id
    	        AND m.fecha >= :fechaInicio
    	        AND m.fecha < :fechaFin
    	    WHERE cr.identificacion = :identificacion
    	    ORDER BY c.numero_cuenta,
    	             m.fecha,
    	             m.movimiento_id
    	    """, nativeQuery = true)
    	List<Map<String, Object>> generarReporte(
    	        @Param("identificacion") String identificacion,
    	        @Param("fechaInicio") LocalDateTime fechaInicio,
    	        @Param("fechaFin") LocalDateTime fechaFin);
    
    
}