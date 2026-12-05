package com.devsu.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.devsu.entity.Cliente;

public interface ClienteRepository
        extends JpaRepository<Cliente, Long> {

	
	
	
	@Modifying
	@Query(value = """
	        UPDATE clientes.cliente
	        SET estado = false
	        WHERE identificacion = :identificacion
	          AND estado = true
	        """, nativeQuery = true)
	int eliminarCliente(
	        @Param("identificacion") String identificacion);


    @Query(value = """
        SELECT
            cliente_id AS "clienteId",
            nombre,
            genero,
            edad,
            identificacion AS "identificacion",
            direccion,
            telefono,
            estado
        FROM clientes.cliente
        WHERE identificacion = :identificacion
        """, nativeQuery = true)
    Optional<Map<String, Object>> consultarCliente(
            @Param("identificacion") String identificacion);


    @Query(value = """
        SELECT
            cliente_id AS "clienteId",
            nombre,
            genero,
            edad,
            identificacion,
            direccion,
            telefono,
            estado
        FROM clientes.cliente
        ORDER BY cliente_id
        """, nativeQuery = true)
    List<Map<String, Object>> consultarClientes();


    @Query(value = """
        SELECT EXISTS (
            SELECT 1
            FROM clientes.cliente
            WHERE identificacion = :identificacion
        )
        """, nativeQuery = true)
    boolean existeCliente(
            @Param("identificacion") String identificacion);
}