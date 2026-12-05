package com.devsu.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IdentificacionDTO {

    @NotBlank(message = "La identificación es obligatoria")
    @Size(max = 30, message = "La identificación no puede superar los 30 caracteres")
    private String identificacion;
}