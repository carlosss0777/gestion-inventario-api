package com.api.gestionInventario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.gestionInventario.dto.request.CategoriaRequestDTO;
import com.api.gestionInventario.dto.request.CategoriaUpdateDTO;
import com.api.gestionInventario.dto.response.CategoriaResponseDTO;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.CategoriaMapper;
import com.api.gestionInventario.model.Categoria;
import com.api.gestionInventario.repository.CategoriaRepository;
import com.api.gestionInventario.service.impl.CategoriaServiceImpl;

@ExtendWith(MockitoExtension.class)
public class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private CategoriaMapper categoriaMapper;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    private Categoria categoria;
    private CategoriaResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        categoria = Categoria.builder()
                .idCategoria(1)
                .nombreCategoria("Electrónica")
                .descripcion("Dispositivos")
                .activo(true)
                .build();

        responseDTO = CategoriaResponseDTO.builder()
                .idCategoria(1)
                .nombreCategoria("Electrónica")
                .descripcion("Dispositivos")
                .build();
    }

    @Test
    void testGetAll_ReturnsList() {
        when(categoriaRepository.findByActivoTrue()).thenReturn(List.of(categoria));
        when(categoriaMapper.toDTO(categoria)).thenReturn(responseDTO);

        List<CategoriaResponseDTO> resultado = categoriaService.getAll();

        assertEquals(1, resultado.size());
        assertEquals("Electrónica", resultado.get(0).getNombreCategoria());
    }

    @Test
    void testGetById_ReturnsDTO() {
        when(categoriaRepository.findByIdCategoriaAndActivoTrue(1)).thenReturn(Optional.of(categoria));
        when(categoriaMapper.toDTO(categoria)).thenReturn(responseDTO);

        CategoriaResponseDTO resultado = categoriaService.getById(1);

        assertEquals(1, resultado.getIdCategoria());
    }

    @Test
    void testGetById_NoExists_ThrowsException() {
        when(categoriaRepository.findByIdCategoriaAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoriaService.getById(99));
    }

    @Test
    void testCreate_Valid_SavesAndReturnsDTO() {
        CategoriaRequestDTO request = new CategoriaRequestDTO("Electrónica", "Dispositivos");

        when(categoriaRepository.existsByNombreCategoriaAndActivoTrue("Electrónica")).thenReturn(false);
        when(categoriaMapper.toEntity(request)).thenReturn(categoria);
        when(categoriaRepository.save(categoria)).thenReturn(categoria);
        when(categoriaMapper.toDTO(categoria)).thenReturn(responseDTO);

        CategoriaResponseDTO resultado = categoriaService.create(request);

        assertNotNull(resultado);
        verify(categoriaRepository).save(categoria);
    }

    @Test
    void testCreate_AlreadyExists_ThrowsException() {
        CategoriaRequestDTO request = new CategoriaRequestDTO("Electrónica", "Dispositivos");

        when(categoriaRepository.existsByNombreCategoriaAndActivoTrue("Electrónica")).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> categoriaService.create(request));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void testUpdate_Valid_UpdatesAndReturnsDTO() {
        CategoriaUpdateDTO update = new CategoriaUpdateDTO("Tecnología", "Nueva desc");
        CategoriaResponseDTO actualizadoDTO = new CategoriaResponseDTO(1, "Tecnología", "Nueva desc");

        when(categoriaRepository.findByIdCategoriaAndActivoTrue(1)).thenReturn(Optional.of(categoria));
        when(categoriaRepository.existsByNombreCategoriaAndActivoTrueAndIdCategoriaNot("Tecnología", 1)).thenReturn(false);
        when(categoriaRepository.save(categoria)).thenReturn(categoria);
        when(categoriaMapper.toDTO(categoria)).thenReturn(actualizadoDTO);

        CategoriaResponseDTO resultado = categoriaService.update(1, update);

        assertEquals("Tecnología", resultado.getNombreCategoria());
        verify(categoriaRepository).save(categoria);
    }

    @Test
    void testDelete_Exists_DeletesCategoria() {
        when(categoriaRepository.findByIdCategoriaAndActivoTrue(1)).thenReturn(Optional.of(categoria));

        categoriaService.delete(1);

        assertFalse(categoria.isActivo());
        verify(categoriaRepository).save(categoria);
    }

    @Test
    void testGetAllWithEmptyList_ReturnsEmptyList() {
        when(categoriaRepository.findByActivoTrue()).thenReturn(List.of());

        List<CategoriaResponseDTO> resultado = categoriaService.getAll();

        assertTrue(resultado.isEmpty());
        verifyNoInteractions(categoriaMapper);
    }

}
