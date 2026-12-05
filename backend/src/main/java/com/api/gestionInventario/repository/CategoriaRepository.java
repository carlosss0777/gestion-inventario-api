package com.api.gestionInventario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.gestionInventario.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    
    List<Categoria> findByActivoTrue();

    Optional<Categoria> findByIdCategoriaAndActivoTrue(Integer idCategoria);

    boolean existsByNombreCategoriaAndActivoTrue(String nombreCategoria);
    
    boolean existsByNombreCategoriaAndActivoTrueAndIdCategoriaNot(String nombreCategoria, Integer idCategoria);
}
