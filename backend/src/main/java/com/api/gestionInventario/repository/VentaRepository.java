package com.api.gestionInventario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.gestionInventario.model.Venta;
import com.api.gestionInventario.model.Enums.EstadoVenta;


public interface VentaRepository extends JpaRepository<Venta, Integer>{

    List<Venta> findAll();

    Optional<Venta> findByIdVenta(Integer idVenta);

    List<Venta> findByUsuario_IdUsuario(Integer idUsuario);

    List<Venta> findDistinctByDetalles_Producto_IdProducto(Integer idProducto);

    List<Venta> findByEstado(EstadoVenta estado);
}
