package com.devsu.service;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.devsu.entity.Cliente;

public interface ClienteService {

	 ResponseEntity<Map<String, Object>> guardarCliente(
	            Cliente cliente);

	    ResponseEntity<Map<String, Object>> consultarCliente(
	            String identificacion);

	
	    ResponseEntity<Map<String, Object>> actualizarCliente(
	            String identificacion, Cliente cliente);

	    ResponseEntity<Map<String, Object>> eliminarCliente(
	            String identificacion);
}