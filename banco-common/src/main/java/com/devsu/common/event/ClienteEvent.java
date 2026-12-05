package com.devsu.common.event;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClienteEvent {

    private Long clienteId;
    private String identificacion;
    private String nombre;
    private Boolean estado;
}