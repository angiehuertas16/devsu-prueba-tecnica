package com.devsu.repository;

import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.devsu.entity.ClienteReferencia;

public interface ClienteReferenciaRepository
        extends JpaRepository<ClienteReferencia, Long> {

    @Query(value = """
        SELECT EXISTS (
            SELECT 1
            FROM cuentas.cliente_referencia
            WHERE cliente_id = :clienteId
            AND estado = true
        )
        """, nativeQuery = true)
    boolean existeClienteActivo(
            @Param("clienteId") Long clienteId);

    @Query(value = """
        SELECT cliente_id AS "clienteId",
               identificacion,
               nombre,
               estado
        FROM cuentas.cliente_referencia
        WHERE identificacion = :identificacion
        """, nativeQuery = true)
    Optional<Map<String, Object>> consultarCliente(
            @Param("identificacion") String identificacion);
}