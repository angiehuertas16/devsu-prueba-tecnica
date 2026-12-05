package com.devsu.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReporteRequestDTO {

    private String identificacion;

    private LocalDate fechaInicio;

    private LocalDate fechaFin;
}