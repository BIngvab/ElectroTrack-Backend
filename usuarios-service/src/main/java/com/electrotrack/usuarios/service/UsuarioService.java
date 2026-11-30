package com.electrotrack.usuarios.service;

import com.electrotrack.usuarios.dto.RegistroRequest;
import com.electrotrack.usuarios.dto.LoginRequest;
import com.electrotrack.usuarios.model.Usuario;
import com.electrotrack.usuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;


@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();


    public UsuarioService(UsuarioRepository usuarioRepository) {

        this.usuarioRepository = usuarioRepository;

    }


    public Usuario registrar(RegistroRequest request) {

        if (usuarioRepository.existsByRut(request.rut())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El RUT ya se encuentra registrado"
            );

        }


        Usuario usuario = new Usuario();

        usuario.setRut(request.rut());

        usuario.setNombre(request.nombre());

        usuario.setPassword(passwordEncoder.encode(request.password()));

        usuario.setRol("TRABAJADOR");

        usuario.setEstado("PENDIENTE");


        return usuarioRepository.save(usuario);

    }


    public Usuario login(LoginRequest request) {

        Usuario usuario = usuarioRepository.findByRut(request.rut())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Credenciales incorrectas"
                ));


        if (!passwordEncoder.matches(
                request.password(), usuario.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales incorrectas"
            );

        }


        if (!"ACTIVO".equals(usuario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La cuenta no se encuentra activa"
            );

        }


        return usuario;

    }
        public List<Usuario> listarUsuarios() {

        return usuarioRepository.findAll();

    }


    public List<Usuario> listarPendientes() {

        return usuarioRepository.findByEstado("PENDIENTE");

    }


    public Usuario aprobarUsuario(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));


        if (!"PENDIENTE".equals(usuario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La cuenta no se encuentra pendiente"
            );

        }


        usuario.setEstado("ACTIVO");


        return usuarioRepository.save(usuario);

    }


    public Usuario rechazarUsuario(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));


        if (!"PENDIENTE".equals(usuario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La cuenta no se encuentra pendiente"
            );

        }


        usuario.setEstado("RECHAZADO");


        return usuarioRepository.save(usuario);

    }
}