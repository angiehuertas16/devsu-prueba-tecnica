package com.devsu.serviceImpl;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.devsu.common.enums.TipoError;
import com.devsu.common.exception.CustomException;
import com.devsu.repository.MovimientoRepository;
import com.devsu.service.ReporteService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {


    private final MovimientoRepository movimientoRepository;

    
    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> generarReporte(
            String identificacion,
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        if (identificacion == null
                || identificacion.isBlank()
                || fechaInicio == null
                || fechaFin == null
                || fechaInicio.isAfter(fechaFin)) {

            throw new CustomException(
                    TipoError.VALOR_INVALIDO);
        }

        List<Map<String, Object>> reporte =
                movimientoRepository.generarReporte(
                        identificacion,
                        fechaInicio.atStartOfDay(),
                        fechaFin.plusDays(1).atStartOfDay());

        Map<String, Object> map = new HashMap<>();

        map.put("codigo", 200);
        map.put("mensaje", "Reporte generado correctamente");
        map.put("data", reporte);

        return new ResponseEntity<>(map, HttpStatus.OK);
    }
    
   }