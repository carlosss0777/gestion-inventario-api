package com.api.gestionInventario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.api.gestionInventario.model.Venta;
import com.api.gestionInventario.model.Enums.EstadoVenta;


public interface VentaRepository extends JpaRepository<Venta, Integer>{

    @EntityGraph(attributePaths = "usuario")
    Page<Venta> findByUsuario_IdUsuario(Integer idUsuario, Pageable pageable);

    @EntityGraph(attributePaths = "usuario")
    Page<Venta> findDistinctByDetalles_Producto_IdProducto(Integer idProducto, Pageable pageable);

    List<Venta> findByEstado(EstadoVenta estado);

    @EntityGraph(attributePaths = {"detalles", "detalles.producto", "usuario"})
    Optional<Venta> findWithDetallesByIdVenta(Integer idVenta);
}
