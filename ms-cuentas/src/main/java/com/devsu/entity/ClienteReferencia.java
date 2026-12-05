package com.devsu.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
@Entity
@Table(name = "cliente_referencia", schema = "cuentas")
public class ClienteReferencia {

    @Id
    private Long clienteId;

    private String identificacion;

    private String nombre;

    private Boolean estado;
}