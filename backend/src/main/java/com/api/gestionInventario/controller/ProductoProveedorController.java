package com.api.gestionInventario.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.gestionInventario.dto.request.ProductoProveedorRequestDTO;
import com.api.gestionInventario.dto.request.ProductoProveedorUpdateDTO;
import com.api.gestionInventario.dto.response.ProductoProveedorResponseDTO;
import com.api.gestionInventario.service.impl.ProductoProveedorServiceImpl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/productos-proveedores")
@RequiredArgsConstructor
public class ProductoProveedorController {

    private final ProductoProveedorServiceImpl service;

    @GetMapping
    public ResponseEntity<List<ProductoProveedorResponseDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoProveedorResponseDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/proveedor/{idProveedor}")
    public ResponseEntity<List<ProductoProveedorResponseDTO>> getProductosPorProveedor(@PathVariable Integer idProveedor) {
        return ResponseEntity.ok(service.getProductosPorProveedor(idProveedor));
    }

    @GetMapping("/producto/{idProducto}")
    public ResponseEntity<List<ProductoProveedorResponseDTO>> getProveedoresPorProducto(@PathVariable Integer idProducto) {
        return ResponseEntity.ok(service.getProveedoresPorProducto(idProducto));
    }

    @PostMapping
    public ResponseEntity<ProductoProveedorResponseDTO> create(@Valid @RequestBody ProductoProveedorRequestDTO dto) {
        ProductoProveedorResponseDTO response = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoProveedorResponseDTO> update(@PathVariable Integer id, @Valid @RequestBody ProductoProveedorUpdateDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
