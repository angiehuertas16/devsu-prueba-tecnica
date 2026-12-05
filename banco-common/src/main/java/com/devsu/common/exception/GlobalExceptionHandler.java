package com.devsu.common.exception;

import java.sql.SQLException;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.devsu.common.dto.ErrorDTO;
import com.devsu.common.enums.TipoError;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorDTO> manejarCustomException(
            CustomException e) {

        return construirRespuesta(e.getTipoError());
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorDTO> manejarBaseDatos(
            DataAccessException e) {

        String codigo = obtenerCodigoSQL(e);

        log.error("Error de base de datos. SQLSTATE: {}", codigo);

        TipoError error = TipoError.desdeCodigoSQL(codigo);

        if (error == TipoError.ERROR_BASE_DATOS
                && e instanceof DataIntegrityViolationException) {

            error = TipoError.ERROR_INTEGRIDAD;
        }

        return construirRespuesta(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> manejarErrorGeneral(
            Exception e) {

        log.error("Error inesperado: {}",
                e.getClass().getSimpleName());

        return construirRespuesta(TipoError.ERROR_INTERNO);
    }

    private String obtenerCodigoSQL(Throwable e) {

        Throwable causa = e;

        while (causa != null) {

            if (causa instanceof SQLException sqlException
                    && sqlException.getSQLState() != null) {

                return sqlException.getSQLState();
            }

            causa = causa.getCause();
        }

        return null;
    }

    private ResponseEntity<ErrorDTO> construirRespuesta(
            TipoError error) {

        return ResponseEntity
                .status(error.getStatus())
                .body(new ErrorDTO(error));
    }
}