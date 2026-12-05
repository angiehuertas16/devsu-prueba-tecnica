package com.devsu.mapper;

import java.util.Map;

import org.springframework.stereotype.Component;
import com.devsu.dto.ClienteResponseDTO;
import com.devsu.entity.Cliente;

@Component
public class ClienteMapper {

    public ClienteResponseDTO toResponse(Cliente cliente) {
        return ClienteResponseDTO.builder()
                .nombre(cliente.getNombre())
                .genero(cliente.getGenero())
                .edad(cliente.getEdad())
                .identificacion(cliente.getIdentificacion())
                .direccion(cliente.getDireccion())
                .telefono(cliente.getTelefono())
                .estado(cliente.getEstado())
                .build();
    }
    
    public ClienteResponseDTO toResponse(Map<String, Object> cliente) {

        return ClienteResponseDTO.builder()
                .nombre((String) cliente.get("nombre"))
                .genero((String) cliente.get("genero"))
                .edad(((Number) cliente.get("edad")).intValue())
                .identificacion((String) cliente.get("identificacion"))
                .direccion((String) cliente.get("direccion"))
                .telefono((String) cliente.get("telefono"))
                .estado((Boolean) cliente.get("estado"))
                .build();
    }
}