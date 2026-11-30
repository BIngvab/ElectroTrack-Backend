package com.electrotrack.usuarios.controller;

import com.electrotrack.usuarios.dto.RegistroRequest;
import com.electrotrack.usuarios.dto.LoginRequest;
import com.electrotrack.usuarios.model.Usuario;
import com.electrotrack.usuarios.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class UsuarioControllerTest {

    private UsuarioService usuarioService;

    private UsuarioController usuarioController;

    private Usuario usuario;


    @BeforeEach
    void setUp() {

        usuarioService = mock(UsuarioService.class);

        usuarioController = new UsuarioController(usuarioService);

        usuario = new Usuario();

        usuario.setRut("11.111.111-1");

        usuario.setNombre("Trabajador Prueba");

        usuario.setRol("TRABAJADOR");

        usuario.setEstado("PENDIENTE");

    }


    @Test
    void registrarUsuarioCorrectamente() {

        RegistroRequest request = new RegistroRequest(
                "11.111.111-1",
                "Trabajador Prueba",
                "Prueba1234"
        );

        when(usuarioService.registrar(request))
                .thenReturn(usuario);


        ResponseEntity<Usuario> respuesta =
                usuarioController.registrar(request);


        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());

        assertEquals(usuario, respuesta.getBody());

        verify(usuarioService).registrar(request);

    }


    @Test
    void iniciarSesionCorrectamente() {

        usuario.setEstado("ACTIVO");

        LoginRequest request = new LoginRequest(
                "11.111.111-1",
                "Prueba1234"
        );

        when(usuarioService.login(request))
                .thenReturn(usuario);


        ResponseEntity<Usuario> respuesta =
                usuarioController.login(request);


        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        assertEquals(usuario, respuesta.getBody());

        verify(usuarioService).login(request);

    }


    @Test
    void listarUsuariosPendientes() {

        when(usuarioService.listarPendientes())
                .thenReturn(List.of(usuario));


        ResponseEntity<List<Usuario>> respuesta =
                usuarioController.listarPendientes();


        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        assertEquals(List.of(usuario), respuesta.getBody());

        verify(usuarioService).listarPendientes();

    }


    @Test
    void aprobarUsuarioCorrectamente() {

        usuario.setEstado("ACTIVO");

        when(usuarioService.aprobarUsuario(1L))
                .thenReturn(usuario);


        ResponseEntity<Usuario> respuesta =
                usuarioController.aprobarUsuario(1L);


        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        assertEquals(usuario, respuesta.getBody());

        verify(usuarioService).aprobarUsuario(1L);

    }


    @Test
    void rechazarUsuarioCorrectamente() {

        usuario.setEstado("RECHAZADO");

        when(usuarioService.rechazarUsuario(1L))
                .thenReturn(usuario);


        ResponseEntity<Usuario> respuesta =
                usuarioController.rechazarUsuario(1L);


        assertEquals(HttpStatus.OK, respuesta.getStatusCode());

        assertEquals(usuario, respuesta.getBody());

        verify(usuarioService).rechazarUsuario(1L);

    }
}