
package com.devsu.repository;

    import java.math.BigDecimal;
    import java.util.List;
    import java.util.Map;
    import java.util.Optional;

    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Modifying;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.repository.query.Param;

    import com.devsu.entity.Cuenta;

    public interface CuentaRepository
            extends JpaRepository<Cuenta, Long>{

        @Query(value = """
            SELECT
                cuenta_id AS "cuentaId",
                numero_cuenta AS "numeroCuenta",
                tipo_cuenta AS "tipoCuenta",
                saldo_inicial AS "saldoInicial",
                saldo_disponible AS "saldoDisponible",
                estado,
                cliente_id AS "clienteId"
            FROM cuentas.cuenta
            WHERE cuenta_id = :cuentaId
            """, nativeQuery = true)
        Optional<Map<String, Object>> consultarCuenta(
                @Param("cuentaId") Long cuentaId);

        
        @Query(value = """
        	    SELECT
        	        cuenta_id AS "cuentaId",
        	        numero_cuenta AS "numeroCuenta",
        	        tipo_cuenta AS "tipoCuenta",
        	        saldo_inicial AS "saldoInicial",
        	        saldo_disponible AS "saldoDisponible",
        	        estado,
        	        cliente_id AS "clienteId"
        	    FROM cuentas.cuenta
        	    WHERE numero_cuenta = :numeroCuenta
        	    """, nativeQuery = true)
        	Optional<Map<String, Object>> consultarCuentaPorNumero(
        	        @Param("numeroCuenta") String numeroCuenta);
        

        @Query(value = """
            SELECT
                cuenta_id AS "cuentaId",
                numero_cuenta AS "numeroCuenta",
                tipo_cuenta AS "tipoCuenta",
                saldo_inicial AS "saldoInicial",
                saldo_disponible AS "saldoDisponible",
                estado,
                cliente_id AS "clienteId"
            FROM cuentas.cuenta
            ORDER BY cuenta_id
            """, nativeQuery = true)
        List<Map<String, Object>> consultarCuentas();


        @Query(value = """
            SELECT
                cuenta_id AS "cuentaId",
                numero_cuenta AS "numeroCuenta",
                tipo_cuenta AS "tipoCuenta",
                saldo_inicial AS "saldoInicial",
                saldo_disponible AS "saldoDisponible",
                estado,
                cliente_id AS "clienteId"
            FROM cuentas.cuenta
            WHERE cliente_id = :clienteId
            ORDER BY cuenta_id
            """, nativeQuery = true)
        List<Map<String, Object>> consultarCuentasPorCliente(
                @Param("clienteId") Long clienteId);


        @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM cuentas.cuenta
                WHERE numero_cuenta = :numeroCuenta
            )
            """, nativeQuery = true)
        boolean existeCuenta(
                @Param("numeroCuenta") String numeroCuenta);


        @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM cuentas.cuenta
                WHERE numero_cuenta = :numeroCuenta
                  AND cuenta_id <> :cuentaId
            )
            """, nativeQuery = true)
        boolean existeOtraCuenta(
                @Param("numeroCuenta") String numeroCuenta,
                @Param("cuentaId") Long cuentaId);


        @Modifying
        @Query(value = """
            UPDATE cuentas.cuenta
            SET numero_cuenta = :numeroCuenta,
                tipo_cuenta = :tipoCuenta,
                estado = :estado
            WHERE cuenta_id = :cuentaId
            """, nativeQuery = true)
        int actualizarCuenta(
                @Param("cuentaId") Long cuentaId,
                @Param("numeroCuenta") String numeroCuenta,
                @Param("tipoCuenta") String tipoCuenta,
                @Param("estado") Boolean estado);


        @Query(value = """
            SELECT
                cuenta_id AS "cuentaId",
                saldo_disponible AS "saldoDisponible",
                estado
            FROM cuentas.cuenta
            WHERE cuenta_id = :cuentaId
            FOR UPDATE
            """, nativeQuery = true)
        Optional<Map<String, Object>> bloquearCuenta(
                @Param("cuentaId") Long cuentaId);


        @Modifying
        @Query(value = """
            UPDATE cuentas.cuenta
            SET saldo_disponible = :saldoDisponible
            WHERE cuenta_id = :cuentaId
            """, nativeQuery = true)
        int actualizarSaldo(
                @Param("cuentaId") Long cuentaId,
                @Param("saldoDisponible") BigDecimal saldoDisponible);
    
    
    
}