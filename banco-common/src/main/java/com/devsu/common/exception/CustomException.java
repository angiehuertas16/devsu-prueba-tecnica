package com.devsu.common.exception;


import com.devsu.common.enums.TipoError;

import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final TipoError tipoError;

    public CustomException(TipoError tipoError) {
        super(tipoError.getMensaje());
        this.tipoError = tipoError;
    }
}