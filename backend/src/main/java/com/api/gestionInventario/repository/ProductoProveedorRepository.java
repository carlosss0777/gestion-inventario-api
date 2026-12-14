package com.api.gestionInventario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.gestionInventario.model.ProductoProveedor;

public interface ProductoProveedorRepository extends JpaRepository<ProductoProveedor, Integer> {
    
    List<ProductoProveedor> findByProducto_IdProducto(Integer idProducto);

    List<ProductoProveedor> findByProveedor_IdProveedor(Integer idProveedor);

    Optional<ProductoProveedor> findByProducto_IdProductoAndProveedor_IdProveedor(Integer idProducto, Integer idProveedor);

    boolean existsByProducto_IdProductoAndProveedor_IdProveedor(Integer idProducto, Integer idProveedor);
}
