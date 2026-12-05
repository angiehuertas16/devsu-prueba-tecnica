package com.devsu.controller;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsu.dto.ReporteRequestDTO;
import com.devsu.service.ReporteService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;


    @PostMapping
    public ResponseEntity<Map<String, Object>> generarReporte(
            @RequestBody ReporteRequestDTO request) {

        return reporteService.generarReporte(
                request.getIdentificacion(),
                request.getFechaInicio(),
                request.getFechaFin());
    }
    

}