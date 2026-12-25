package com.api.gestionInventario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.api.gestionInventario.dto.request.DetalleVentaRequestDTO;
import com.api.gestionInventario.dto.request.VentaRequestDTO;
import com.api.gestionInventario.dto.response.VentaResponseDTO;
import com.api.gestionInventario.dto.response.VentaResumenDTO;
import com.api.gestionInventario.exception.InsufficientStockException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.DetalleVentaMapper;
import com.api.gestionInventario.mapper.VentaMapper;
import com.api.gestionInventario.model.Categoria;
import com.api.gestionInventario.model.DetalleVenta;
import com.api.gestionInventario.model.Enums.EstadoVenta;
import com.api.gestionInventario.model.Enums.RolUsuario;
import com.api.gestionInventario.model.Enums.TipoMovimiento;
import com.api.gestionInventario.model.Enums.TipoOrigen;
import com.api.gestionInventario.model.MovimientoInventario;
import com.api.gestionInventario.model.Producto;
import com.api.gestionInventario.model.Usuario;
import com.api.gestionInventario.model.Venta;
import com.api.gestionInventario.repository.MovimientoInventarioRepository;
import com.api.gestionInventario.repository.ProductoRepository;
import com.api.gestionInventario.repository.VentaRepository;
import com.api.gestionInventario.service.impl.VentaServiceImpl;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaMapper ventaMapper;

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private DetalleVentaMapper detalleVentaMapper;

    @Mock
    private MovimientoInventarioRepository movimientoRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Usuario usuario;
    private Producto producto;
    private VentaResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder()
                .idUsuario(5)
                .nombreUsuario("Carlo")
                .apellidoUsuario("Ayala")
                .username("carlo")
                .passwordHash("encoded")
                .rol(RolUsuario.OPERADOR)
                .activo(true)
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities()));

        Categoria categoria = Categoria.builder()
                .idCategoria(1)
                .nombreCategoria("Electrónica")
                .activo(true)
                .build();

        producto = Producto.builder()
                .idProducto(2)
                .categoria(categoria)
                .nombreProducto("Teclado")
                .precio(new BigDecimal("2.50"))
                .stock(7)
                .stockMinimo(2)
                .activo(true)
                .build();

        responseDTO = VentaResponseDTO.builder()
                .idVenta(10)
                .vendedor("Carlo Ayala")
                .cliente("Cliente de mostrador")
                .total(new BigDecimal("5.00"))
                .build();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testGet_MapsPageOfFilteredSales() {
        Venta venta = Venta.builder().idVenta(10).estado(EstadoVenta.ANULADA).build();
        VentaResumenDTO summary = VentaResumenDTO.builder()
                .idVenta(10)
                .estado(EstadoVenta.ANULADA)
                .build();
        PageRequest pageable = PageRequest.of(0, 10);
        when(ventaRepository.buscar(EstadoVenta.ANULADA, pageable))
                .thenReturn(new PageImpl<>(List.of(venta)));
        when(ventaMapper.toVentaResumenDTO(venta)).thenReturn(summary);

        Page<VentaResumenDTO> result = ventaService.get(EstadoVenta.ANULADA, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(summary, result.getContent().get(0));
        verify(ventaRepository).buscar(EstadoVenta.ANULADA, pageable);
        verify(ventaMapper).toVentaResumenDTO(venta);
    }

    @Test
    void testGetById_WhenMissing_ThrowsNotFound() {
        when(ventaRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> ventaService.getById(99));
    }

    @Test
    void testAnularVenta_UpdatesEstadoAndSavesSale() {
        Venta venta = Venta.builder().idVenta(10).estado(EstadoVenta.COMPLETADA).build();
        when(ventaRepository.findById(10)).thenReturn(Optional.of(venta));

        ventaService.anularVenta(10);

        assertEquals(EstadoVenta.ANULADA, venta.getEstado());
        verify(ventaRepository).save(venta);
    }

    @Test
    void testAnularVenta_WhenMissing_ThrowsNotFound() {
        when(ventaRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> ventaService.anularVenta(99));

        verify(ventaRepository, never()).save(any());
    }

    @Test
    void testCreate_SavesSaleDetailsAndStockMovements() {
        DetalleVentaRequestDTO detailRequest = new DetalleVentaRequestDTO(2, 2);
        VentaRequestDTO request = new VentaRequestDTO(
                "Cliente de mostrador", "Venta de prueba", List.of(detailRequest));
        List<MovimientoInventario> savedMovements = new ArrayList<>();

        when(productoRepository.findActivoByIdForUpdate(2)).thenReturn(Optional.of(producto));
        when(detalleVentaMapper.toEntity(eq(detailRequest), any(Venta.class), same(producto)))
                .thenAnswer(invocation -> DetalleVenta.builder()
                        .venta(invocation.getArgument(1))
                        .producto(invocation.getArgument(2))
                        .cantidad(detailRequest.getCantidad())
                        .precioUnitario(producto.getPrecio())
                        .build());
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> {
            Venta sale = invocation.getArgument(0);
            sale.setIdVenta(10);
            return sale;
        });
        when(ventaMapper.toVentaDetalladaDTO(any(Venta.class))).thenReturn(responseDTO);
        doAnswer(invocation -> {
            Iterable<MovimientoInventario> movements = invocation.getArgument(0);
            movements.forEach(savedMovements::add);
            return savedMovements;
        }).when(movimientoRepository).saveAll(any());

        VentaResponseDTO result = ventaService.create(request);

        ArgumentCaptor<Venta> saleCaptor = ArgumentCaptor.forClass(Venta.class);
        verify(ventaRepository).save(saleCaptor.capture());
        Venta savedSale = saleCaptor.getValue();

        assertEquals(responseDTO, result);
        assertEquals(usuario, savedSale.getUsuario());
        assertEquals(new BigDecimal("5.00"), savedSale.getTotal());
        assertEquals(1, savedSale.getDetalles().size());
        assertEquals(5, producto.getStock());
        assertEquals(1, savedMovements.size());
        assertEquals(savedSale, savedMovements.get(0).getVenta());
        assertEquals(usuario, savedMovements.get(0).getUsuario());
        assertEquals(TipoMovimiento.SALIDA, savedMovements.get(0).getTipoMovimiento());
        assertEquals(TipoOrigen.VENTA, savedMovements.get(0).getTipoOrigen());
        assertEquals("Venta de prueba", savedMovements.get(0).getMotivo());
    }

    @Test
    void testCreate_WhenProductMissing_DoesNotSaveSaleOrMovement() {
        DetalleVentaRequestDTO detailRequest = new DetalleVentaRequestDTO(99, 1);
        VentaRequestDTO request = new VentaRequestDTO(
                "Cliente de mostrador", null, List.of(detailRequest));
        when(productoRepository.findActivoByIdForUpdate(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> ventaService.create(request));

        verify(ventaRepository, never()).save(any());
        verify(movimientoRepository, never()).saveAll(any());
    }

    @Test
    void testCreate_WhenStockInsufficient_DoesNotSaveSaleOrMovement() {
        producto.setStock(1);
        DetalleVentaRequestDTO detailRequest = new DetalleVentaRequestDTO(2, 2);
        VentaRequestDTO request = new VentaRequestDTO(
                "Cliente de mostrador", null, List.of(detailRequest));
        when(productoRepository.findActivoByIdForUpdate(2)).thenReturn(Optional.of(producto));

        assertThrows(InsufficientStockException.class, () -> ventaService.create(request));

        assertEquals(1, producto.getStock());
        verify(ventaRepository, never()).save(any());
        verify(movimientoRepository, never()).saveAll(any());
    }
}
