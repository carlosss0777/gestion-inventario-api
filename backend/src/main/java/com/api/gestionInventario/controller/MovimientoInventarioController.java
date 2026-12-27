package com.api.gestionInventario.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.gestionInventario.dto.response.MovimientoInventarioResponseDTO;
import com.api.gestionInventario.model.Enums.TipoMovimiento;
import com.api.gestionInventario.service.impl.MovimientoInventarioServiceImpl;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
public class MovimientoInventarioController {

    private final MovimientoInventarioServiceImpl service;

    @GetMapping
    public ResponseEntity<List<MovimientoInventarioResponseDTO>> 
    get(@RequestParam(required = false) Integer producto,
        @RequestParam(required = false) Integer usuario,
        @RequestParam(required = false) TipoMovimiento tipo) {
        
        return ResponseEntity.ok(service.get(producto, usuario, tipo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoInventarioResponseDTO> getById(@PathVariable Integer id) {
        
        return ResponseEntity.ok(service.getById(id));
    }
    
    
}
