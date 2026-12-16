package com.api.gestionInventario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.gestionInventario.dto.request.ProductoProveedorRequestDTO;
import com.api.gestionInventario.dto.request.ProductoProveedorUpdateDTO;
import com.api.gestionInventario.dto.response.ProductoProveedorResponseDTO;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.ProductoProveedorMapper;
import com.api.gestionInventario.model.Categoria;
import com.api.gestionInventario.model.Producto;
import com.api.gestionInventario.model.ProductoProveedor;
import com.api.gestionInventario.model.Proveedor;
import com.api.gestionInventario.repository.ProductoProveedorRepository;
import com.api.gestionInventario.repository.ProductoRepository;
import com.api.gestionInventario.repository.ProveedorRepository;
import com.api.gestionInventario.service.impl.ProductoProveedorServiceImpl;

@ExtendWith(MockitoExtension.class)
class ProductoProveedorServiceTest {

    @Mock
    private ProductoProveedorMapper productoProveedorMapper;

    @Mock
    private ProductoProveedorRepository productoProveedorRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private ProveedorRepository proveedorRepository;

    @InjectMocks
    private ProductoProveedorServiceImpl productoProveedorService;

    private Producto producto;
    private Proveedor proveedor;
    private ProductoProveedor productoProveedor;
    private ProductoProveedorResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        Categoria categoria = Categoria.builder()
                .idCategoria(1)
                .nombreCategoria("Electrónica")
                .activo(true)
                .build();

        producto = Producto.builder()
                .idProducto(1)
                .categoria(categoria)
                .nombreProducto("Teclado")
                .precio(new BigDecimal("25.50"))
                .stock(0)
                .stockMinimo(4)
                .activo(true)
                .build();

        proveedor = Proveedor.builder()
                .idProveedor(2)
                .nombreProveedor("Distribuidora Central")
                .correo("ventas@central.com")
                .telefono("22223333")
                .direccion("San Salvador")
                .activo(true)
                .build();

        productoProveedor = ProductoProveedor.builder()
                .idProductoProveedor(3)
                .producto(producto)
                .proveedor(proveedor)
                .precioCompra(new BigDecimal("15.00"))
                .build();

        responseDTO = ProductoProveedorResponseDTO.builder()
                .idProductoProveedor(3)
                .producto("Teclado")
                .proveedor("Distribuidora Central")
                .precioCompra(new BigDecimal("15.00"))
                .build();
    }

    @Test
    void testGetAll_ReturnsAssociations() {
        when(productoProveedorRepository.findAll()).thenReturn(List.of(productoProveedor));
        when(productoProveedorMapper.toDTO(productoProveedor)).thenReturn(responseDTO);

        List<ProductoProveedorResponseDTO> result = productoProveedorService.getAll();

        assertEquals(1, result.size());
        assertEquals("Teclado", result.get(0).getProducto());
    }

    @Test
    void testGetAll_WhenEmpty_ReturnsEmptyList() {
        when(productoProveedorRepository.findAll()).thenReturn(List.of());

        List<ProductoProveedorResponseDTO> result = productoProveedorService.getAll();

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetById_WhenMissing_ThrowsNotFound() {
        when(productoProveedorRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productoProveedorService.getById(99));
    }

    @Test
    void testCreate_SavesAssociation() {
        ProductoProveedorRequestDTO request = new ProductoProveedorRequestDTO(
                1, 2, new BigDecimal("15.00"));
        when(productoRepository.findByIdProductoAndActivoTrue(1)).thenReturn(Optional.of(producto));
        when(proveedorRepository.findByIdProveedorAndActivoTrue(2)).thenReturn(Optional.of(proveedor));
        when(productoProveedorRepository
                .existsByProducto_IdProductoAndProveedor_IdProveedor(1, 2)).thenReturn(false);
        when(productoProveedorRepository.save(any(ProductoProveedor.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(productoProveedorMapper.toDTO(any(ProductoProveedor.class))).thenReturn(responseDTO);

        ProductoProveedorResponseDTO result = productoProveedorService.create(request);

        assertEquals(3, result.getIdProductoProveedor());
        assertEquals(new BigDecimal("15.00"), result.getPrecioCompra());
        ArgumentCaptor<ProductoProveedor> associationCaptor =
                ArgumentCaptor.forClass(ProductoProveedor.class);
        verify(productoProveedorRepository).save(associationCaptor.capture());
        assertEquals(producto, associationCaptor.getValue().getProducto());
        assertEquals(proveedor, associationCaptor.getValue().getProveedor());
        assertEquals(new BigDecimal("15.00"), associationCaptor.getValue().getPrecioCompra());
    }

    @Test
    void testCreate_WhenProductMissing_ThrowsNotFound() {
        ProductoProveedorRequestDTO request = new ProductoProveedorRequestDTO(
                99, 2, new BigDecimal("15.00"));
        when(productoRepository.findByIdProductoAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productoProveedorService.create(request));
        verify(productoProveedorRepository, never()).save(any());
    }

    @Test
    void testCreate_WhenProviderMissing_ThrowsNotFound() {
        ProductoProveedorRequestDTO request = new ProductoProveedorRequestDTO(
                1, 99, new BigDecimal("15.00"));
        when(productoRepository.findByIdProductoAndActivoTrue(1)).thenReturn(Optional.of(producto));
        when(proveedorRepository.findByIdProveedorAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productoProveedorService.create(request));
        verify(productoProveedorRepository, never()).save(any());
    }

    @Test
    void testCreate_WhenAssociationAlreadyExists_ThrowsConflict() {
        ProductoProveedorRequestDTO request = new ProductoProveedorRequestDTO(
                1, 2, new BigDecimal("15.00"));
        when(productoRepository.findByIdProductoAndActivoTrue(1)).thenReturn(Optional.of(producto));
        when(proveedorRepository.findByIdProveedorAndActivoTrue(2)).thenReturn(Optional.of(proveedor));
        when(productoProveedorRepository
                .existsByProducto_IdProductoAndProveedor_IdProveedor(1, 2)).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> productoProveedorService.create(request));
        verify(productoProveedorRepository, never()).save(any());
    }

    @Test
    void testGetProductsByProvider_ReturnsAssociations() {
        when(proveedorRepository.findByIdProveedorAndActivoTrue(2)).thenReturn(Optional.of(proveedor));
        when(productoProveedorRepository.findByProveedor_IdProveedor(2))
                .thenReturn(List.of(productoProveedor));
        when(productoProveedorMapper.toDTO(productoProveedor)).thenReturn(responseDTO);

        List<ProductoProveedorResponseDTO> result = productoProveedorService.getProductosPorProveedor(2);

        assertEquals(1, result.size());
        assertEquals("Distribuidora Central", result.get(0).getProveedor());
    }

    @Test
    void testGetProductsByProvider_WhenProviderMissing_ThrowsNotFound() {
        when(proveedorRepository.findByIdProveedorAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productoProveedorService.getProductosPorProveedor(99));
    }

    @Test
    void testGetProvidersByProduct_ReturnsAssociations() {
        when(productoRepository.findByIdProductoAndActivoTrue(1)).thenReturn(Optional.of(producto));
        when(productoProveedorRepository.findByProducto_IdProducto(1))
                .thenReturn(List.of(productoProveedor));
        when(productoProveedorMapper.toDTO(productoProveedor)).thenReturn(responseDTO);

        List<ProductoProveedorResponseDTO> result = productoProveedorService.getProveedoresPorProducto(1);

        assertEquals(1, result.size());
        assertEquals("Teclado", result.get(0).getProducto());
    }

    @Test
    void testGetProvidersByProduct_WhenProductMissing_ThrowsNotFound() {
        when(productoRepository.findByIdProductoAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productoProveedorService.getProveedoresPorProducto(99));
    }

    @Test
    void testUpdate_ChangesPurchasePrice() {
        ProductoProveedorUpdateDTO update = new ProductoProveedorUpdateDTO(new BigDecimal("17.25"));
        ProductoProveedorResponseDTO updatedDTO = ProductoProveedorResponseDTO.builder()
                .idProductoProveedor(3)
                .producto("Teclado")
                .proveedor("Distribuidora Central")
                .precioCompra(new BigDecimal("17.25"))
                .build();
        when(productoProveedorRepository.findById(3)).thenReturn(Optional.of(productoProveedor));
        when(productoProveedorRepository.save(productoProveedor)).thenReturn(productoProveedor);
        when(productoProveedorMapper.toDTO(productoProveedor)).thenReturn(updatedDTO);

        ProductoProveedorResponseDTO result = productoProveedorService.update(3, update);

        assertEquals(new BigDecimal("17.25"), productoProveedor.getPrecioCompra());
        assertEquals(new BigDecimal("17.25"), result.getPrecioCompra());
        verify(productoProveedorRepository).save(productoProveedor);
    }

    @Test
    void testUpdate_WhenAssociationMissing_ThrowsNotFound() {
        when(productoProveedorRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productoProveedorService.update(99, new ProductoProveedorUpdateDTO()));
    }

    @Test
    void testDelete_DeletesAssociation() {
        when(productoProveedorRepository.existsById(3)).thenReturn(true);

        productoProveedorService.delete(3);

        verify(productoProveedorRepository).deleteById(3);
    }

    @Test
    void testDelete_WhenAssociationMissing_ThrowsNotFound() {
        when(productoProveedorRepository.existsById(99)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> productoProveedorService.delete(99));
        verify(productoProveedorRepository, never()).deleteById(any());
    }
}
