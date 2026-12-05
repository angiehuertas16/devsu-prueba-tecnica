package com.devsu.common.enums;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TipoError {

    // Errores de negocio
    CLIENTE_NO_ENCONTRADO(
        "NEG001", "El cliente no existe",
        HttpStatus.NOT_FOUND),

    CLIENTE_DUPLICADO(
        "NEG002", "Ya existe un cliente con esa identificación",
        HttpStatus.CONFLICT),

    CUENTA_NO_ENCONTRADA(
        "NEG003", "La cuenta no existe",
        HttpStatus.NOT_FOUND),

    CUENTA_DUPLICADA(
        "NEG004", "El número de cuenta ya existe",
        HttpStatus.CONFLICT),

    SALDO_INSUFICIENTE(
        "NEG005", "Saldo no disponible",
        HttpStatus.BAD_REQUEST),

    CUENTA_INACTIVA(
        "NEG006", "La cuenta se encuentra inactiva",
        HttpStatus.BAD_REQUEST),

    MOVIMIENTO_NO_ENCONTRADO(
        "NEG007", "El movimiento no existe",
        HttpStatus.NOT_FOUND),

    VALOR_INVALIDO(
        "NEG008", "El valor ingresado no es válido",
        HttpStatus.BAD_REQUEST),

    // Errores de base de datos
    REGISTRO_DUPLICADO(
        "23505", "El registro ya existe",
        HttpStatus.CONFLICT),

    CAMPO_OBLIGATORIO(
        "23502", "Existen campos obligatorios sin diligenciar",
        HttpStatus.BAD_REQUEST),

    REFERENCIA_INVALIDA(
        "23503", "El registro tiene una referencia inválida",
        HttpStatus.CONFLICT),

    LONGITUD_INVALIDA(
        "22001", "Un campo supera la longitud permitida",
        HttpStatus.BAD_REQUEST),

    VALOR_FUERA_DE_RANGO(
        "22003", "Valor numérico fuera del rango permitido",
        HttpStatus.BAD_REQUEST),

    ERROR_INTEGRIDAD(
        "DB001", "Error de integridad de datos",
        HttpStatus.CONFLICT),

    ERROR_BASE_DATOS(
        "DB002", "Error al ejecutar la operación en base de datos",
        HttpStatus.INTERNAL_SERVER_ERROR),

    // Errores generales
    ERROR_INTERNO(
        "GEN001", "Ha ocurrido un error inesperado",
        HttpStatus.INTERNAL_SERVER_ERROR);

    private final String codigo;
    private final String mensaje;
    private final HttpStatus status;

    public static TipoError desdeCodigoSQL(String codigo) {

        for (TipoError error : values()) {
            if (error.getCodigo().equals(codigo)) {
                return error;
            }
        }

        return ERROR_BASE_DATOS;
    }
}