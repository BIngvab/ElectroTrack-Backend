package com.electrotrack.usuarios.repository;

import com.electrotrack.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;


public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByRut(String rut);


    boolean existsByRut(String rut);


    List<Usuario> findByEstado(String estado);

}