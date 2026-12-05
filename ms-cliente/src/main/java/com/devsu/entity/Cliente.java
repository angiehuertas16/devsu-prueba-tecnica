package com.devsu.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@ToString
@Entity
@Table(name = "cliente", schema = "clientes")
public class Cliente extends Persona {

	
	@NotBlank(message = "La contraseña es obligatoria")
	@Pattern(
	    regexp = "^[0-9]{4,6}$",
	    message = "La contraseña debe contener entre 4 y 6 dígitos"
	)
    private String contrasena;
	
	@NotNull(message = "El estado es obligatorio")
    private Boolean estado;

}