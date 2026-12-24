package com.api.gestionInventario.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.api.gestionInventario.dto.request.VentaRequestDTO;
import com.api.gestionInventario.dto.response.VentaResponseDTO;
import com.api.gestionInventario.model.Enums.EstadoVenta;
import com.api.gestionInventario.service.impl.VentaServiceImpl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaServiceImpl service;

    @GetMapping
    public ResponseEntity<List<VentaResponseDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaResponseDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<VentaResponseDTO> create(@Valid @RequestBody VentaRequestDTO dto) {
        VentaResponseDTO response = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/estado")
    public ResponseEntity<List<VentaResponseDTO>> getByEstado(@RequestParam EstadoVenta estado){
        return ResponseEntity.ok(service.getByEstado(estado));
    }

    @PutMapping("/anular/{id}")
    public ResponseEntity<Void> anularVenta(@PathVariable Integer id){
        service.anularVenta(id);
        return ResponseEntity.noContent().build();
    }

}
