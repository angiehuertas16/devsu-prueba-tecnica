package com.devsu.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.devsu.dto.IdentificacionDTO;
import com.devsu.entity.Cliente;
import com.devsu.service.ClienteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> guardarCliente(
            @Valid @RequestBody Cliente cliente) {

        return clienteService.guardarCliente(cliente);
    }

    @PostMapping("/consultar")
    public ResponseEntity<Map<String, Object>> consultarCliente(
            @Valid @RequestBody IdentificacionDTO request) {
        return clienteService.consultarCliente(
                request.getIdentificacion());
    }

    @PutMapping
    public ResponseEntity<Map<String, Object>> actualizarCliente(
            @Valid @RequestBody Cliente cliente) {
        return clienteService.actualizarCliente(
                cliente.getIdentificacion(), cliente);
    }

    @PatchMapping("/desactivar")
    public ResponseEntity<Map<String, Object>> eliminarCliente(
            @Valid @RequestBody IdentificacionDTO request) {
        return clienteService.eliminarCliente(
                request.getIdentificacion());
    }
}