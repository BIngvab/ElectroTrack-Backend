package com.electrotrack.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(

    @NotBlank
    String rut,

    @NotBlank
    String nombre,

    @NotBlank
    @Size(min = 8)
    String password

) {

}