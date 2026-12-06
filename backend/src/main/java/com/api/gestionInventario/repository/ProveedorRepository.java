package com.api.gestionInventario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.gestionInventario.model.Proveedor;

public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {

    List<Proveedor> findByActivoTrue();

    Optional<Proveedor> findByIdProveedorAndActivoTrue(Integer idProveedor);

    boolean existsByCorreo(String correo);

    boolean existsByCorreoAndIdProveedorNot(String correo, Integer idProveedor);
}
