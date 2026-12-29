package com.api.gestionInventario.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.api.gestionInventario.model.Compra;
import com.api.gestionInventario.model.Venta;
import com.api.gestionInventario.model.Enums.EstadoCompra;
import com.api.gestionInventario.model.Enums.EstadoVenta;

public interface CompraRepository extends JpaRepository<Compra, Integer> {

    @EntityGraph(attributePaths = "usuario")
    Page<Venta> findByUsuario_IdUsuario(Integer idUsuario, Pageable pageable);

    @EntityGraph(attributePaths = "usuario")
    Page<Venta> findDistinctByDetalles_Producto_IdProducto(Integer idProducto, Pageable pageable);

    List<Venta> findByEstado(EstadoCompra estado);

    @Query("""
        SELECT c FROM Compra c
        WHERE (:estado IS NULL OR v.estado = :estado)
    """)
    Page<Venta> buscar(@Param("estado") EstadoVenta estado, Pageable pageable);

}
