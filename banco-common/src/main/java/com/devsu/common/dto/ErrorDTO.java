package com.devsu.common.dto;



import com.devsu.common.enums.TipoError;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ErrorDTO {

    private final String codigo;
    private final String mensaje;
    private final int status;

    public ErrorDTO(TipoError error) {
        this.codigo = error.getCodigo();
        this.mensaje = error.getMensaje();
        this.status = error.getStatus().value();
    }
}