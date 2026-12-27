package com.api.gestionInventario.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.api.gestionInventario.model.MovimientoInventario;
import com.api.gestionInventario.model.Enums.TipoMovimiento;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Integer> {

    @Query("""
    SELECT m FROM MovimientoInventario m
    WHERE (:idProducto IS NULL OR m.producto.idProducto = :idProducto)
      AND (:idUsuario IS NULL OR m.usuario.idUsuario = :idUsuario)
      AND (:tipo IS NULL OR m.tipoMovimiento = :tipo)
    """)
    List<MovimientoInventario> buscar(
        @Param("idProducto") Integer idProducto,
        @Param("idUsuario") Integer idUsuario,
        @Param("tipo") TipoMovimiento tipo
    );
    
}
