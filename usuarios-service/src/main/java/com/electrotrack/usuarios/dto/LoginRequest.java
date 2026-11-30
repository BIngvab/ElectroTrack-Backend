package com.electrotrack.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

    @NotBlank
    String rut,

    @NotBlank
    String password

) {

}