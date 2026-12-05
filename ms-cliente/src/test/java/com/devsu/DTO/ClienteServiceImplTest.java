package com.devsu.DTO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.common.enums.TipoError;
import com.devsu.common.exception.CustomException;
import com.devsu.dto.ClienteResponseDTO;
import com.devsu.entity.Cliente;
import com.devsu.mapper.ClienteMapper;
import com.devsu.repository.ClienteRepository;
import com.devsu.serviceImpl.ClienteServiceImpl;


import org.springframework.context.ApplicationEventPublisher;
import com.devsu.common.event.ClienteEvent;
import org.mockito.ArgumentCaptor;


@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

	
	@Mock
	private ApplicationEventPublisher eventPublisher;

		
    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ClienteMapper clienteMapper;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private Cliente cliente;
    private ClienteResponseDTO clienteResponse;

    @BeforeEach
    void setUp() {

        cliente = new Cliente();

        cliente.setNombre("Jose Lema");
        cliente.setGenero("Masculino");
        cliente.setEdad(35);
        cliente.setIdentificacion("1234567890");
        cliente.setDireccion("Otavalo");
        cliente.setTelefono("098254785");
        cliente.setContrasena("1234");
        cliente.setEstado(true);

        clienteResponse = ClienteResponseDTO.builder()
                .nombre(cliente.getNombre())
                .genero(cliente.getGenero())
                .edad(cliente.getEdad())
                .identificacion(cliente.getIdentificacion())
                .direccion(cliente.getDireccion())
                .telefono(cliente.getTelefono())
                .estado(cliente.getEstado())
                .build();
    }

    @Test
    void guardarClienteExitosamente() {

        when(clienteRepository.existeCliente("1234567890"))
                .thenReturn(false);

        when(clienteRepository.save(cliente))
                .thenReturn(cliente);

        when(clienteMapper.toResponse(cliente))
                .thenReturn(clienteResponse);

        ResponseEntity<Map<String, Object>> response =
                clienteService.guardarCliente(cliente);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(201, response.getBody().get("codigo"));
        assertEquals(clienteResponse, response.getBody().get("data"));

        verify(clienteRepository).save(cliente);
        
        verify(eventPublisher).publishEvent(any(ClienteEvent.class));
    }

    @Test
    void guardarClienteDuplicado() {

        when(clienteRepository.existeCliente("1234567890"))
                .thenReturn(true);

        CustomException exception = assertThrows(
                CustomException.class,
                () -> clienteService.guardarCliente(cliente));

        assertEquals(
                TipoError.CLIENTE_DUPLICADO,
                exception.getTipoError());

        verify(clienteRepository, never())
                .save(any(Cliente.class));
    }

    @Test
    void consultarClienteExitosamente() {

        Map<String, Object> datosCliente = Map.of(
                "clienteId", 1L,
                "nombre", "Jose Lema",
                "identificacion", "1234567890",
                "estado", true
        );

        when(clienteRepository.consultarCliente("1234567890"))
                .thenReturn(Optional.of(datosCliente));

        when(clienteMapper.toResponse(datosCliente))
                .thenReturn(clienteResponse);

        ResponseEntity<Map<String, Object>> response =
                clienteService.consultarCliente("1234567890");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(clienteResponse, response.getBody().get("data"));
        
    }

    @Test
    void consultarClienteNoEncontrado() {

        when(clienteRepository.consultarCliente("1234567890"))
                .thenReturn(Optional.empty());

        CustomException exception = assertThrows(
                CustomException.class,
                () -> clienteService.consultarCliente("1234567890"));

        assertEquals(
                TipoError.CLIENTE_NO_ENCONTRADO,
                exception.getTipoError());
    }

    @Test
    void actualizarClienteExitosamente() {

        Map<String, Object> datosCliente = Map.of(
                "clienteId", 1L,
                "identificacion", "1234567890"
        );

        when(clienteRepository.consultarCliente("1234567890"))
                .thenReturn(Optional.of(datosCliente));

        when(clienteRepository.save(cliente))
                .thenReturn(cliente);

        when(clienteMapper.toResponse(cliente))
                .thenReturn(clienteResponse);

        // Intentamos modificar la identificación.
        cliente.setIdentificacion("9999999999");

        ResponseEntity<Map<String, Object>> response =
                clienteService.actualizarCliente(
                        "1234567890", cliente);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        // Verificamos que conserve la identificación original.
        assertEquals("1234567890", cliente.getIdentificacion());
        assertEquals(1L, cliente.getClienteId());

        verify(clienteRepository).save(cliente);
        verify(eventPublisher).publishEvent(any(ClienteEvent.class));
    }

    @Test
    void actualizarClienteNoEncontrado() {

        when(clienteRepository.consultarCliente("1234567890"))
                .thenReturn(Optional.empty());

        CustomException exception = assertThrows(
                CustomException.class,
                () -> clienteService.actualizarCliente(
                        "1234567890", cliente));

        assertEquals(
                TipoError.CLIENTE_NO_ENCONTRADO,
                exception.getTipoError());

        verify(clienteRepository, never())
                .save(any(Cliente.class));
    }

    @Test
    void eliminarClienteExitosamente() {

        String identificacion = "1234567890";

        Map<String, Object> datos = Map.of(
                "clienteId", 1L,
                "identificacion", identificacion,
                "nombre", "Jose Lema",
                "estado", false);

        when(clienteRepository.eliminarCliente(identificacion))
                .thenReturn(1);

        when(clienteRepository.consultarCliente(identificacion))
                .thenReturn(Optional.of(datos));

        ResponseEntity<Map<String, Object>> respuesta =
                clienteService.eliminarCliente(identificacion);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        assertEquals(200, respuesta.getBody().get("codigo"));

        ArgumentCaptor<ClienteEvent> captor =
                ArgumentCaptor.forClass(ClienteEvent.class);

        verify(eventPublisher).publishEvent(captor.capture());

        assertFalse(captor.getValue().getEstado());

        assertEquals(1L, captor.getValue().getClienteId());
    }
    

    @Test
    void eliminarClienteNoEncontrado() {

        when(clienteRepository.eliminarCliente("1234567890"))
                .thenReturn(0);

        when(clienteRepository.existeCliente("1234567890"))
                .thenReturn(false);

        CustomException exception = assertThrows(
                CustomException.class,
                () -> clienteService.eliminarCliente("1234567890"));

        assertEquals(
                TipoError.CLIENTE_NO_ENCONTRADO,
                exception.getTipoError());
    }

    @Test
    void eliminarClientePreviamenteInactivo() {

        String identificacion = "1234567890";

        Map<String, Object> datos = Map.of(
                "clienteId", 1L,
                "identificacion", identificacion,
                "nombre", "Jose Lema",
                "estado", false);

        when(clienteRepository.eliminarCliente(identificacion))
                .thenReturn(0);

        when(clienteRepository.existeCliente(identificacion))
                .thenReturn(true);

        when(clienteRepository.consultarCliente(identificacion))
                .thenReturn(Optional.of(datos));

        ResponseEntity<Map<String, Object>> respuesta =
                clienteService.eliminarCliente(identificacion);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        verify(eventPublisher).publishEvent(any(ClienteEvent.class));
    }
}