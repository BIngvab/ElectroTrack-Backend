package com.electrotrack.usuarios.service;

import com.electrotrack.usuarios.dto.RegistroRequest;
import com.electrotrack.usuarios.dto.LoginRequest;
import com.electrotrack.usuarios.model.Usuario;
import com.electrotrack.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class UsuarioServiceTest {

    private UsuarioRepository usuarioRepository;

    private UsuarioService usuarioService;

    private Usuario usuario;

    private BCryptPasswordEncoder passwordEncoder;


    @BeforeEach
    void setUp() {

        usuarioRepository = mock(UsuarioRepository.class);

        usuarioService = new UsuarioService(usuarioRepository);

        passwordEncoder = new BCryptPasswordEncoder();

        usuario = new Usuario();

        usuario.setRut("11.111.111-1");

        usuario.setNombre("Trabajador Prueba");

        usuario.setPassword(passwordEncoder.encode("Prueba1234"));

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

        when(usuarioRepository.existsByRut(request.rut()))
                .thenReturn(false);

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        Usuario resultado = usuarioService.registrar(request);


        assertEquals(request.rut(), resultado.getRut());

        assertEquals(request.nombre(), resultado.getNombre());

        assertEquals("TRABAJADOR", resultado.getRol());

        assertEquals("PENDIENTE", resultado.getEstado());

        assertTrue(passwordEncoder.matches(
                request.password(), resultado.getPassword()));

        verify(usuarioRepository).save(any(Usuario.class));

    }


    @Test
    void registrarUsuarioConRutDuplicado() {

        RegistroRequest request = new RegistroRequest(
                "11.111.111-1",
                "Trabajador Prueba",
                "Prueba1234"
        );

        when(usuarioRepository.existsByRut(request.rut()))
                .thenReturn(true);


        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.registrar(request)
        );


        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(usuarioRepository, never()).save(any(Usuario.class));

    }


    @Test
    void iniciarSesionCorrectamente() {

        usuario.setEstado("ACTIVO");

        LoginRequest request = new LoginRequest(
                "11.111.111-1",
                "Prueba1234"
        );

        when(usuarioRepository.findByRut(request.rut()))
                .thenReturn(Optional.of(usuario));


        Usuario resultado = usuarioService.login(request);


        assertEquals(usuario, resultado);

        assertEquals("ACTIVO", resultado.getEstado());

    }


    @Test
    void iniciarSesionConUsuarioInexistente() {

        LoginRequest request = new LoginRequest(
                "99.999.999-9",
                "Prueba1234"
        );

        when(usuarioRepository.findByRut(request.rut()))
                .thenReturn(Optional.empty());


        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.login(request)
        );


        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());

    }


    @Test
    void iniciarSesionConPasswordIncorrecta() {

        usuario.setEstado("ACTIVO");

        LoginRequest request = new LoginRequest(
                "11.111.111-1",
                "Incorrecta123"
        );

        when(usuarioRepository.findByRut(request.rut()))
                .thenReturn(Optional.of(usuario));


        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.login(request)
        );


        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());

    }


    @Test
    void iniciarSesionConCuentaPendiente() {

        LoginRequest request = new LoginRequest(
                "11.111.111-1",
                "Prueba1234"
        );

        when(usuarioRepository.findByRut(request.rut()))
                .thenReturn(Optional.of(usuario));


        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.login(request)
        );


        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

    }


    @Test
    void iniciarSesionConCuentaRechazada() {

        usuario.setEstado("RECHAZADO");

        LoginRequest request = new LoginRequest(
                "11.111.111-1",
                "Prueba1234"
        );

        when(usuarioRepository.findByRut(request.rut()))
                .thenReturn(Optional.of(usuario));


        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.login(request)
        );


        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

    }


    @Test
    void listarUsuariosCorrectamente() {

        when(usuarioRepository.findAll())
                .thenReturn(List.of(usuario));


        List<Usuario> resultado = usuarioService.listarUsuarios();


        assertEquals(1, resultado.size());

        assertEquals(usuario, resultado.get(0));

    }


    @Test
    void listarUsuariosPendientes() {

        when(usuarioRepository.findByEstado("PENDIENTE"))
                .thenReturn(List.of(usuario));


        List<Usuario> resultado = usuarioService.listarPendientes();


        assertEquals(1, resultado.size());

        assertEquals("PENDIENTE", resultado.get(0).getEstado());

    }


    @Test
    void aprobarUsuarioCorrectamente() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);


        Usuario resultado = usuarioService.aprobarUsuario(1L);


        assertEquals("ACTIVO", resultado.getEstado());

        verify(usuarioRepository).save(usuario);

    }


    @Test
    void aprobarUsuarioInexistente() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.empty());


        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.aprobarUsuario(1L)
        );


        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

    }


    @Test
    void aprobarUsuarioNoPendiente() {

        usuario.setEstado("ACTIVO");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));


        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.aprobarUsuario(1L)
        );


        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(usuarioRepository, never()).save(any(Usuario.class));

    }


    @Test
    void rechazarUsuarioCorrectamente() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);


        Usuario resultado = usuarioService.rechazarUsuario(1L);


        assertEquals("RECHAZADO", resultado.getEstado());

        verify(usuarioRepository).save(usuario);

    }


    @Test
    void rechazarUsuarioInexistente() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.empty());


        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.rechazarUsuario(1L)
        );


        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

    }


    @Test
    void rechazarUsuarioNoPendiente() {

        usuario.setEstado("ACTIVO");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));


        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.rechazarUsuario(1L)
        );


        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(usuarioRepository, never()).save(any(Usuario.class));

    }
}