package com.devsu.service;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.http.ResponseEntity;

public interface ReporteService {

    ResponseEntity<Map<String, Object>> generarReporte(
            String identificacion,
            LocalDate fechaInicio,
            LocalDate fechaFin);
}