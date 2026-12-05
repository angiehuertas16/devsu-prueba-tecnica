CREATE SCHEMA IF NOT EXISTS clientes AUTHORIZATION banco_user;

CREATE SCHEMA IF NOT EXISTS cuentas AUTHORIZATION banco_user;


CREATE TABLE clientes.cliente (
    cliente_id BIGINT GENERATED ALWAYS AS IDENTITY,
    nombre VARCHAR(150) NOT NULL,
    genero VARCHAR(20) NOT NULL,
    edad INTEGER NOT NULL,
    identificacion VARCHAR(30) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    contrasena VARCHAR(6) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_cliente
        PRIMARY KEY (cliente_id),

    CONSTRAINT uk_cliente_identificacion
        UNIQUE (identificacion)
);

CREATE TABLE cuentas.cuenta (
    cuenta_id BIGINT GENERATED ALWAYS AS IDENTITY,
    numero_cuenta VARCHAR(30) NOT NULL,
    tipo_cuenta VARCHAR(20) NOT NULL,
    saldo_inicial NUMERIC(19,2) NOT NULL,
    saldo_disponible NUMERIC(19,2) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    cliente_id BIGINT NOT NULL,

    CONSTRAINT pk_cuenta PRIMARY KEY (cuenta_id),

    CONSTRAINT uk_cuenta_numero UNIQUE (numero_cuenta)
);


CREATE TABLE cuentas.movimiento (
    movimiento_id BIGINT GENERATED ALWAYS AS IDENTITY,
    cuenta_id BIGINT NOT NULL,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo_movimiento VARCHAR(20) NOT NULL,
    valor NUMERIC(19,2) NOT NULL,
    saldo NUMERIC(19,2) NOT NULL,

    CONSTRAINT pk_movimiento
        PRIMARY KEY (movimiento_id),

    CONSTRAINT fk_movimiento_cuenta
        FOREIGN KEY (cuenta_id)
        REFERENCES cuentas.cuenta (cuenta_id)
);
CREATE INDEX IF NOT EXISTS idx_cuenta_cliente
ON cuentas.cuenta (cliente_id);

CREATE INDEX IF NOT EXISTS idx_movimiento_cuenta_fecha
ON cuentas.movimiento (cuenta_id, fecha);


CREATE TABLE cuentas.cliente_referencia (
    cliente_id BIGINT NOT NULL,
    identificacion VARCHAR(30) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    estado BOOLEAN NOT NULL,

    CONSTRAINT pk_cliente_referencia
        PRIMARY KEY (cliente_id),

    CONSTRAINT uk_cliente_referencia_identificacion
        UNIQUE (identificacion)
);
