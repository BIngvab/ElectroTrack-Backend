package com.electrotrack.usuarios.controller;

import com.electrotrack.usuarios.dto.RegistroRequest;
import com.electrotrack.usuarios.dto.LoginRequest;
import com.electrotrack.usuarios.model.Usuario;
import com.electrotrack.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;


    public UsuarioController(UsuarioService usuarioService) {

        this.usuarioService = usuarioService;

    }


    @PostMapping("/registro")
    public ResponseEntity<Usuario> registrar(
            @Valid @RequestBody RegistroRequest request) {

        Usuario usuario = usuarioService.registrar(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuario);

    }


    @PostMapping("/login")
    public ResponseEntity<Usuario> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(usuarioService.login(request));

    }


    @GetMapping("/pendientes")
    public ResponseEntity<List<Usuario>> listarPendientes() {

        return ResponseEntity.ok(
                usuarioService.listarPendientes());

    }


    @PutMapping("/{id}/aprobar")
    public ResponseEntity<Usuario> aprobarUsuario(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                usuarioService.aprobarUsuario(id));

    }


    @PutMapping("/{id}/rechazar")
    public ResponseEntity<Usuario> rechazarUsuario(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                usuarioService.rechazarUsuario(id));

    }
}