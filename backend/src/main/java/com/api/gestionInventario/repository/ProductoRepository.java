package com.api.gestionInventario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.api.gestionInventario.model.Producto;

import jakarta.persistence.LockModeType;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findByActivoTrue();
    Optional<Producto> findByIdProductoAndActivoTrue(Integer idProducto);
    List<Producto> findByCategoria_IdCategoriaAndActivoTrue(Integer idCategoria);

    boolean existsByNombreProducto(String nombreProducto);

    List<Producto> findByNombreProductoContainingIgnoreCaseAndActivoTrue(String nombreProducto);

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.stock <= p.stockMinimo")
    List<Producto> findProductosConStockBajo();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.idProducto = :id AND p.activo = true")
    Optional<Producto> findActivoByIdForUpdate(@Param("id") Integer id);

}
