package com.electrotrack.usuarios.config;

import com.electrotrack.usuarios.model.Usuario;
import com.electrotrack.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class SecurityConfigTest {

    private SecurityConfig securityConfig;

    private UsuarioRepository usuarioRepository;

    private UserDetailsService userDetailsService;

    private Usuario usuario;


    @BeforeEach
    void setUp() {

        securityConfig = new SecurityConfig();

        usuarioRepository = mock(UsuarioRepository.class);

        userDetailsService =
                securityConfig.userDetailsService(usuarioRepository);


        usuario = new Usuario();

        usuario.setRut("11.111.111-1");

        usuario.setNombre("Trabajador Prueba");

        usuario.setPassword("passwordCodificada");

        usuario.setRol("TRABAJADOR");

        usuario.setEstado("ACTIVO");

    }


    @Test
    void passwordEncoderDebeCodificarPassword() {

        PasswordEncoder encoder =
                securityConfig.passwordEncoder();

        String password = "Prueba1234";

        String passwordCodificada = encoder.encode(password);


        assertNotEquals(password, passwordCodificada);

        assertTrue(encoder.matches(password, passwordCodificada));

        assertFalse(encoder.matches("Incorrecta", passwordCodificada));

    }


    @Test
    void debeCargarUsuarioActivo() {

        when(usuarioRepository.findByRut(usuario.getRut()))
                .thenReturn(Optional.of(usuario));


        UserDetails resultado =
                userDetailsService.loadUserByUsername(usuario.getRut());


        assertEquals(usuario.getRut(), resultado.getUsername());

        assertEquals(usuario.getPassword(), resultado.getPassword());

        assertTrue(resultado.isEnabled());

        assertTrue(resultado.getAuthorities().stream()
                .anyMatch(rol ->
                        rol.getAuthority().equals("ROLE_TRABAJADOR")));

    }


    @Test
    void debeCargarUsuarioAdministrador() {

        usuario.setRol("ADMINISTRADOR");

        when(usuarioRepository.findByRut(usuario.getRut()))
                .thenReturn(Optional.of(usuario));


        UserDetails resultado =
                userDetailsService.loadUserByUsername(usuario.getRut());


        assertTrue(resultado.isEnabled());

        assertTrue(resultado.getAuthorities().stream()
                .anyMatch(rol ->
                        rol.getAuthority().equals("ROLE_ADMINISTRADOR")));

    }


    @Test
    void debeDeshabilitarUsuarioPendiente() {

        usuario.setEstado("PENDIENTE");

        when(usuarioRepository.findByRut(usuario.getRut()))
                .thenReturn(Optional.of(usuario));


        UserDetails resultado =
                userDetailsService.loadUserByUsername(usuario.getRut());


        assertFalse(resultado.isEnabled());

    }


    @Test
    void debeDeshabilitarUsuarioRechazado() {

        usuario.setEstado("RECHAZADO");

        when(usuarioRepository.findByRut(usuario.getRut()))
                .thenReturn(Optional.of(usuario));


        UserDetails resultado =
                userDetailsService.loadUserByUsername(usuario.getRut());


        assertFalse(resultado.isEnabled());

    }


    @Test
    void debeLanzarExcepcionSiUsuarioNoExiste() {

        when(usuarioRepository.findByRut("99.999.999-9"))
                .thenReturn(Optional.empty());


        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(
                        "99.999.999-9")
        );

    }
}