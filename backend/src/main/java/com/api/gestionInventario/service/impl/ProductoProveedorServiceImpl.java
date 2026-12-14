package com.api.gestionInventario.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.gestionInventario.dto.request.ProductoProveedorRequestDTO;
import com.api.gestionInventario.dto.request.ProductoProveedorUpdateDTO;
import com.api.gestionInventario.dto.response.ProductoProveedorResponseDTO;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.ProductoProveedorMapper;
import com.api.gestionInventario.model.Producto;
import com.api.gestionInventario.model.ProductoProveedor;
import com.api.gestionInventario.model.Proveedor;
import com.api.gestionInventario.repository.ProductoProveedorRepository;
import com.api.gestionInventario.repository.ProductoRepository;
import com.api.gestionInventario.repository.ProveedorRepository;
import com.api.gestionInventario.service.ProductoProveedorService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoProveedorServiceImpl implements ProductoProveedorService{

    private final ProductoProveedorMapper mapper;
    private final ProductoProveedorRepository repository;
    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProductoProveedorResponseDTO> getAll() {
        
        return repository.findAll().stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoProveedorResponseDTO getById(Integer id) {
        
        ProductoProveedor prodProv = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro una asociacion con id: " + id));

        return mapper.toDTO(prodProv);
    }

    @Override
    public ProductoProveedorResponseDTO create(ProductoProveedorRequestDTO dto) {
        
        // Validar que el producto exista
        Producto producto = productoRepository.findByIdProductoAndActivoTrue(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro un producto con id: " + dto.getIdProducto()));

        // Validar que el proveedor exista
        Proveedor proveedor = proveedorRepository.findByIdProveedorAndActivoTrue(dto.getIdProveedor())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro un proveedor con id: " + dto.getIdProducto()));

        // duplicados
        if(repository.existsByProducto_IdProductoAndProveedor_IdProveedor(dto.getIdProducto(), dto.getIdProveedor())){
            throw new ResourceAlreadyExistsException(
                    "El producto con id " + dto.getIdProducto()
                            + " ya está asociado al proveedor con id: "
                            + dto.getIdProveedor()
            );
        }

        ProductoProveedor productoProveedor = ProductoProveedor.builder()
                .proveedor(proveedor)
                .producto(producto)
                .precioCompra(dto.getPrecioCompra())
                .build();

        repository.save(productoProveedor);
        return mapper.toDTO(productoProveedor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoProveedorResponseDTO> getProductosPorProveedor(Integer idProveedor) {
        
        // Verificar que el proveedor exista
        Proveedor proveedor = proveedorRepository.findByIdProveedorAndActivoTrue(idProveedor)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro un proveedor con id: " + idProveedor));

        List<ProductoProveedor> productos = repository.findByProveedor_IdProveedor(idProveedor);

        return productos.stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoProveedorResponseDTO> getProveedoresPorProducto(Integer idProducto) {
        
        // Verificar que el producto exista
        Producto producto = productoRepository.findByIdProductoAndActivoTrue(idProducto)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro un producto con id: " + idProducto));

        return repository.findByProducto_IdProducto(idProducto).stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public ProductoProveedorResponseDTO update(Integer idProductoProveedor, ProductoProveedorUpdateDTO dto) {
        
        ProductoProveedor productoProveedor = repository.findById(idProductoProveedor)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro una asociacion con id " + idProductoProveedor));

        if(dto.getPrecioCompra() != null){
            productoProveedor.setPrecioCompra(dto.getPrecioCompra());
        }

        ProductoProveedor actualizado = repository.save(productoProveedor);
        return mapper.toDTO(actualizado);
    }

    @Override
    @Transactional
    public void delete(Integer idProductoProveedor) {
        
        if(!repository.existsById(idProductoProveedor)){
            throw new ResourceNotFoundException("No se encontro una asociacion con id: " + idProductoProveedor);
        }

        repository.deleteById(idProductoProveedor);
    }

    
}
