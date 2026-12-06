package com.api.gestionInventario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.gestionInventario.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    List<Usuario> findByActivoTrue();

    Optional<Usuario> findByIdUsuarioAndActivoTrue(Integer idUsuario);

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsernameAndIdUsuarioNot(String username, Integer idUsuario);
}
