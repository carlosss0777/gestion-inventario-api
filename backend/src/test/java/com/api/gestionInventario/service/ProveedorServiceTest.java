package com.api.gestionInventario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.gestionInventario.dto.request.ProveedorRequestDTO;
import com.api.gestionInventario.dto.request.ProveedorUpdateDTO;
import com.api.gestionInventario.dto.response.ProveedorResponseDTO;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.ProveedorMapper;
import com.api.gestionInventario.model.Proveedor;
import com.api.gestionInventario.repository.ProveedorRepository;
import com.api.gestionInventario.service.impl.ProveedorServiceImpl;

@ExtendWith(MockitoExtension.class)
class ProveedorServiceTest {

    @Mock
    private ProveedorRepository proveedorRepository;

    @Mock
    private ProveedorMapper proveedorMapper;

    @InjectMocks
    private ProveedorServiceImpl proveedorService;

    private Proveedor proveedor;
    private ProveedorResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        proveedor = Proveedor.builder()
                .idProveedor(1)
                .nombreProveedor("Distribuidora Central")
                .correo("ventas@central.com")
                .telefono("22223333")
                .direccion("San Salvador")
                .activo(true)
                .build();

        responseDTO = new ProveedorResponseDTO(
                1, "Distribuidora Central", "ventas@central.com", "22223333", "San Salvador");
    }

    @Test
    void testGetAll_ReturnsActiveProviders() {
        when(proveedorRepository.findByActivoTrue()).thenReturn(List.of(proveedor));
        when(proveedorMapper.toDTO(proveedor)).thenReturn(responseDTO);

        List<ProveedorResponseDTO> result = proveedorService.getAll();

        assertEquals(1, result.size());
        assertEquals("Distribuidora Central", result.get(0).getNombreProveedor());
    }

    @Test
    void testGetAll_WhenEmpty_ReturnsEmptyList() {
        when(proveedorRepository.findByActivoTrue()).thenReturn(List.of());

        List<ProveedorResponseDTO> result = proveedorService.getAll();

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetById_WhenMissing_ThrowsNotFound() {
        when(proveedorRepository.findByIdProveedorAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> proveedorService.getById(99));
    }

    @Test
    void testCreate_SavesAndReturnsProvider() {
        ProveedorRequestDTO request = new ProveedorRequestDTO(
                "Distribuidora Central", "ventas@central.com", "22223333", "San Salvador");
        when(proveedorRepository.existsByCorreo(request.getCorreo())).thenReturn(false);
        when(proveedorMapper.toEntity(request)).thenReturn(proveedor);
        when(proveedorRepository.save(proveedor)).thenReturn(proveedor);
        when(proveedorMapper.toDTO(proveedor)).thenReturn(responseDTO);

        ProveedorResponseDTO result = proveedorService.create(request);

        assertEquals(responseDTO, result);
        verify(proveedorRepository).save(proveedor);
    }

    @Test
    void testCreate_WhenEmailExists_ThrowsConflictAndDoesNotSave() {
        ProveedorRequestDTO request = new ProveedorRequestDTO(
                "Distribuidora Central", "ventas@central.com", "22223333", "San Salvador");
        when(proveedorRepository.existsByCorreo(request.getCorreo())).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> proveedorService.create(request));
        verify(proveedorRepository, never()).save(any());
    }

    @Test
    void testUpdate_ChangesProvidedFields() {
        ProveedorUpdateDTO update = new ProveedorUpdateDTO(
                "Distribuidora Nueva", null, "22224444", null);
        ProveedorResponseDTO updatedDTO = new ProveedorResponseDTO(
                1, "Distribuidora Nueva", "ventas@central.com", "22224444", "San Salvador");
        when(proveedorRepository.findByIdProveedorAndActivoTrue(1)).thenReturn(Optional.of(proveedor));
        when(proveedorRepository.save(proveedor)).thenReturn(proveedor);
        when(proveedorMapper.toDTO(proveedor)).thenReturn(updatedDTO);

        ProveedorResponseDTO result = proveedorService.update(1, update);

        assertEquals("Distribuidora Nueva", proveedor.getNombreProveedor());
        assertEquals("22224444", proveedor.getTelefono());
        assertEquals(updatedDTO, result);
        verify(proveedorRepository, never()).existsByCorreoAndIdProveedorNot(any(), any());
    }

    @Test
    void testUpdate_WhenEmailBelongsToAnotherProvider_ThrowsConflict() {
        ProveedorUpdateDTO update = new ProveedorUpdateDTO(
                null, "otro@central.com", null, null);
        when(proveedorRepository.findByIdProveedorAndActivoTrue(1)).thenReturn(Optional.of(proveedor));
        when(proveedorRepository.existsByCorreoAndIdProveedorNot("otro@central.com", 1)).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> proveedorService.update(1, update));
        verify(proveedorRepository, never()).save(any());
    }

    @Test
    void testUpdate_WhenProviderMissing_ThrowsNotFound() {
        when(proveedorRepository.findByIdProveedorAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> proveedorService.update(99, new ProveedorUpdateDTO()));
    }

    @Test
    void testDelete_SoftDeletesProvider() {
        when(proveedorRepository.findByIdProveedorAndActivoTrue(1)).thenReturn(Optional.of(proveedor));

        proveedorService.delete(1);

        assertFalse(proveedor.isActivo());
        verify(proveedorRepository).save(proveedor);
    }
}
