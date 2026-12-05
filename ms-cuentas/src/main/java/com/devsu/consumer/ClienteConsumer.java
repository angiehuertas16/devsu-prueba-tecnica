package com.devsu.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.common.event.ClienteEvent;
import com.devsu.config.RabbitMQConfig;
import com.devsu.entity.ClienteReferencia;
import com.devsu.repository.ClienteReferenciaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteConsumer {

    private final ClienteReferenciaRepository
            clienteReferenciaRepository;

    @Transactional
    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void recibirCliente(ClienteEvent evento) {

        ClienteReferencia cliente = new ClienteReferencia();

        cliente.setClienteId(evento.getClienteId());
        cliente.setIdentificacion(evento.getIdentificacion());
        cliente.setNombre(evento.getNombre());
        cliente.setEstado(evento.getEstado());

        clienteReferenciaRepository.save(cliente);

        log.info("Cliente sincronizado correctamente. ID: {}",
                evento.getClienteId());
    }
}