package com.api.gestionInventario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.gestionInventario.dto.response.MovimientoInventarioResponseDTO;
import com.api.gestionInventario.mapper.MovimientoInventarioMapper;
import com.api.gestionInventario.model.Enums.TipoMovimiento;
import com.api.gestionInventario.model.MovimientoInventario;
import com.api.gestionInventario.repository.MovimientoInventarioRepository;
import com.api.gestionInventario.service.impl.MovimientoInventarioServiceImpl;

@ExtendWith(MockitoExtension.class)
class MovimientoInventarioServiceTest {

    @Mock
    private MovimientoInventarioMapper mapper;

    @Mock
    private MovimientoInventarioRepository repository;

    @InjectMocks
    private MovimientoInventarioServiceImpl service;

    @Test
    void testGet_WithFilters_ReturnsMappedMovements() {
        MovimientoInventario movimiento = MovimientoInventario.builder()
                .idMovimiento(7)
                .build();
        MovimientoInventarioResponseDTO response = MovimientoInventarioResponseDTO.builder()
                .idMovimiento(7)
                .idProducto(2)
                .tipoMovimiento(TipoMovimiento.SALIDA)
                .build();

        when(repository.buscar(2, 5, TipoMovimiento.SALIDA)).thenReturn(List.of(movimiento));
        when(mapper.toDTO(movimiento)).thenReturn(response);

        List<MovimientoInventarioResponseDTO> result =
                service.get(2, 5, TipoMovimiento.SALIDA);

        assertEquals(1, result.size());
        assertEquals(response, result.get(0));
        verify(repository).buscar(2, 5, TipoMovimiento.SALIDA);
        verify(mapper).toDTO(movimiento);
    }

    @Test
    void testGet_WithoutFilters_ReturnsAllMappedMovements() {
        when(repository.buscar(null, null, null)).thenReturn(List.of());

        List<MovimientoInventarioResponseDTO> result = service.get(null, null, null);

        assertEquals(List.of(), result);
        verify(repository).buscar(null, null, null);
    }
}
