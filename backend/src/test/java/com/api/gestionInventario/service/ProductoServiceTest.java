package com.api.gestionInventario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.gestionInventario.dto.request.ProductoRequestDTO;
import com.api.gestionInventario.dto.request.ProductoUpdateDTO;
import com.api.gestionInventario.dto.response.ProductoResponseDTO;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.ProductoMapper;
import com.api.gestionInventario.model.Categoria;
import com.api.gestionInventario.model.Enums.NivelStock;
import com.api.gestionInventario.model.Producto;
import com.api.gestionInventario.repository.CategoriaRepository;
import com.api.gestionInventario.repository.ProductoRepository;
import com.api.gestionInventario.service.impl.ProductoServiceImpl;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    private final ProductoMapper productoMapper = new ProductoMapper();
    private ProductoServiceImpl productoService;

    private Categoria categoria;
    private Producto producto;

    @BeforeEach
    void setUp() {
        productoService = new ProductoServiceImpl(
                productoRepository, productoMapper, categoriaRepository);

        categoria = Categoria.builder()
                .idCategoria(1)
                .nombreCategoria("Electrónica")
                .activo(true)
                .build();

        producto = Producto.builder()
                .idProducto(1)
                .categoria(categoria)
                .nombreProducto("Teclado")
                .precio(new BigDecimal("25.50"))
                .stock(8)
                .stockMinimo(3)
                .descripcion("Teclado mecánico")
                .activo(true)
                .build();

    }

    @Test
    void testGetAll_ReturnsActiveProducts() {
        when(productoRepository.findByActivoTrue()).thenReturn(List.of(producto));

        List<ProductoResponseDTO> result = productoService.getAll();

        assertEquals(1, result.size());
        assertEquals("Teclado", result.get(0).getNombreProducto());
    }

    @Test
    void testGetAll_WhenEmpty_ReturnsEmptyList() {
        when(productoRepository.findByActivoTrue()).thenReturn(List.of());

        List<ProductoResponseDTO> result = productoService.getAll();

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetById_WhenMissing_ThrowsNotFound() {
        when(productoRepository.findByIdProductoAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productoService.getById(99));
    }

    @Test
    void testCreate_SavesProduct() {
        ProductoRequestDTO request = new ProductoRequestDTO(
                1, "Teclado", new BigDecimal("25.50"), 3, 8, "Teclado mecánico");
        when(categoriaRepository.findByIdCategoriaAndActivoTrue(1)).thenReturn(Optional.of(categoria));
        when(productoRepository.existsByNombreProducto("Teclado")).thenReturn(false);
        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductoResponseDTO result = productoService.create(request);

        assertEquals("Teclado", result.getNombreProducto());
        assertEquals(8, result.getStockActual());
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    void testCreate_WhenCategoryMissing_ThrowsNotFound() {
        ProductoRequestDTO request = new ProductoRequestDTO(
                99, "Teclado", new BigDecimal("25.50"), null, null, null);
        when(categoriaRepository.findByIdCategoriaAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productoService.create(request));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void testCreate_WhenNameAlreadyExists_ThrowsConflict() {
        ProductoRequestDTO request = new ProductoRequestDTO(
                1, "Teclado", new BigDecimal("25.50"), null, null, null);
        when(categoriaRepository.findByIdCategoriaAndActivoTrue(1)).thenReturn(Optional.of(categoria));
        when(productoRepository.existsByNombreProducto("Teclado")).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> productoService.create(request));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void testUpdate_WithoutCategory_UpdatesProductFields() {
        ProductoUpdateDTO update = new ProductoUpdateDTO(
                null, "Teclado USB", new BigDecimal("20.00"), 2, null);
        when(productoRepository.findByIdProductoAndActivoTrue(1)).thenReturn(Optional.of(producto));
        when(productoRepository.save(producto)).thenReturn(producto);

        ProductoResponseDTO result = productoService.update(1, update);

        assertEquals("Teclado USB", producto.getNombreProducto());
        assertEquals(new BigDecimal("20.00"), producto.getPrecio());
        assertEquals(2, producto.getStockMinimo());
        assertEquals("Teclado USB", result.getNombreProducto());
        assertEquals(NivelStock.ALTO, result.getNivelStock());
        verify(categoriaRepository, never()).findByIdCategoriaAndActivoTrue(any());
        verify(productoRepository).save(producto);
    }

    @Test
    void testUpdate_WhenCategoryMissing_ThrowsNotFound() {
        ProductoUpdateDTO update = new ProductoUpdateDTO(99, null, null, null, null);
        when(productoRepository.findByIdProductoAndActivoTrue(1)).thenReturn(Optional.of(producto));
        when(categoriaRepository.findByIdCategoriaAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productoService.update(1, update));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void testConsultarStockBajo_ReturnsLowStockProducts() {
        Producto productoBajo = Producto.builder()
                .idProducto(2)
                .categoria(categoria)
                .nombreProducto("Mouse")
                .precio(new BigDecimal("10.00"))
                .stock(1)
                .stockMinimo(4)
                .activo(true)
                .build();
        when(productoRepository.findProductosConStockBajo()).thenReturn(List.of(productoBajo));

        List<ProductoResponseDTO> result = productoService.consultarStockBajo();

        assertEquals(1, result.size());
        assertEquals(NivelStock.BAJO, result.get(0).getNivelStock());
    }

    @Test
    void testConsultarStockBajo_WhenEmpty_ReturnsEmptyList() {
        when(productoRepository.findProductosConStockBajo()).thenReturn(List.of());

        List<ProductoResponseDTO> result = productoService.consultarStockBajo();

        assertTrue(result.isEmpty());
    }

    @Test
    void testDelete_SoftDeletesProduct() {
        when(productoRepository.findByIdProductoAndActivoTrue(1)).thenReturn(Optional.of(producto));

        productoService.delete(1);

        assertFalse(producto.isActivo());
        verify(productoRepository).save(producto);
    }
}
