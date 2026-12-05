package com.devsu.serviceImpl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.common.enums.TipoError;
import com.devsu.common.exception.CustomException;
import com.devsu.entity.Cliente;
import com.devsu.mapper.ClienteMapper;
import com.devsu.repository.ClienteRepository;
import com.devsu.service.ClienteService;

import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import com.devsu.common.event.ClienteEvent;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final ApplicationEventPublisher eventPublisher;
    
    @Override
    @Transactional
    public ResponseEntity<Map<String, Object>> guardarCliente(
            Cliente cliente) {

        if (clienteRepository.existeCliente(
                cliente.getIdentificacion())) {

            throw new CustomException(
                    TipoError.CLIENTE_DUPLICADO);
        }

        cliente.setClienteId(null);

        Cliente clienteGuardado =
                clienteRepository.save(cliente);
        
        publicarEvento(clienteGuardado);

        Map<String, Object> map = new HashMap<>();

        map.put("codigo", 201);
        map.put("mensaje", "Cliente creado correctamente");
        map.put("data", clienteMapper.toResponse(clienteGuardado));

        return new ResponseEntity<>(map, HttpStatus.CREATED);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> consultarCliente(
            String identificacion) {

    	 Map<String, Object> cliente = clienteRepository
    	            .consultarCliente(identificacion)
    	            .orElseThrow(() -> new CustomException(
    	                    TipoError.CLIENTE_NO_ENCONTRADO));

    	    Map<String, Object> map = new HashMap<>();

    	    map.put("codigo", 200);
    	    map.put("mensaje", "Cliente consultado correctamente");
    	    map.put("data", clienteMapper.toResponse(cliente));

    	    return new ResponseEntity<>(map, HttpStatus.OK);
    }

    @Override
    @Transactional
    public ResponseEntity<Map<String, Object>> actualizarCliente(
            String identificacion, Cliente cliente) {

        Map<String, Object> clienteActual = clienteRepository
                .consultarCliente(identificacion)
                .orElseThrow(() -> new CustomException(
                        TipoError.CLIENTE_NO_ENCONTRADO));

        Long clienteId = ((Number) clienteActual
                .get("clienteId")).longValue();

        cliente.setClienteId(clienteId);
        cliente.setIdentificacion(identificacion);

        Cliente clienteActualizado = clienteRepository.save(cliente);
        
        publicarEvento(clienteActualizado);

        Map<String, Object> map = new HashMap<>();

        map.put("codigo", 200);
        map.put("mensaje", "Cliente actualizado correctamente");
        map.put("data", clienteMapper.toResponse(clienteActualizado));

        return new ResponseEntity<>(map, HttpStatus.OK);
    }
    
    
    @Override
    @Transactional
    public ResponseEntity<Map<String, Object>> eliminarCliente(
            String identificacion) {

        int registros =
                clienteRepository.eliminarCliente(identificacion);

        if (registros == 0
                && !clienteRepository.existeCliente(identificacion)) {

            throw new CustomException(
                    TipoError.CLIENTE_NO_ENCONTRADO);
        }
  
        Map<String, Object> cliente =
                clienteRepository.consultarCliente(identificacion)
                        .orElseThrow(() -> new CustomException(
                                TipoError.CLIENTE_NO_ENCONTRADO));
 
        eventPublisher.publishEvent(
                new ClienteEvent(
                        ((Number) cliente.get("clienteId")).longValue(),
                        (String) cliente.get("identificacion"),
                        (String) cliente.get("nombre"),
                        (Boolean) cliente.get("estado")
                )
        );

        Map<String, Object> map = new HashMap<>();

        map.put("codigo", 200);
        map.put("mensaje", "Cliente desactivado correctamente");

        return new ResponseEntity<>(map, HttpStatus.OK);
    }
    
    private void publicarEvento(Cliente cliente) {

        eventPublisher.publishEvent(
                new ClienteEvent(
                        cliente.getClienteId(),
                        cliente.getIdentificacion(),
                        cliente.getNombre(),
                        cliente.getEstado()
                )
        );
    }
    
}