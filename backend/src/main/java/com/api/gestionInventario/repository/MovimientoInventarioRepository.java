package com.api.gestionInventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.gestionInventario.model.MovimientoInventario;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Integer> {

    
}
