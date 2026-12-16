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
import org.springframework.security.crypto.password.PasswordEncoder;

import com.api.gestionInventario.dto.request.UsuarioRequestDTO;
import com.api.gestionInventario.dto.request.UsuarioUpdateDTO;
import com.api.gestionInventario.dto.response.UsuarioResponseDTO;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.UsuarioMapper;
import com.api.gestionInventario.model.Enums.RolUsuario;
import com.api.gestionInventario.model.Usuario;
import com.api.gestionInventario.repository.UsuarioRepository;
import com.api.gestionInventario.service.impl.UsuarioServiceImpl;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private UsuarioMapper usuarioMapper;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuario;
    private UsuarioResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder()
                .idUsuario(1)
                .nombreUsuario("Carlo")
                .apellidoUsuario("Ayala")
                .username("carlo")
                .passwordHash("encoded-password")
                .rol(RolUsuario.ADMIN)
                .activo(true)
                .build();

        responseDTO = UsuarioResponseDTO.builder()
                .idUsuario(1)
                .nombre("Carlo")
                .apellido("Ayala")
                .username("carlo")
                .rol(RolUsuario.ADMIN)
                .build();
    }

    @Test
    void testGetAllUsers_ReturnsActiveUsers() {
        when(usuarioRepository.findByActivoTrue()).thenReturn(List.of(usuario));
        when(usuarioMapper.toDTO(usuario)).thenReturn(responseDTO);

        List<UsuarioResponseDTO> result = usuarioService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("carlo", result.get(0).getUsername());
    }

    @Test
    void testGetAllUsers_WhenEmpty_ReturnsEmptyList() {
        when(usuarioRepository.findByActivoTrue()).thenReturn(List.of());

        List<UsuarioResponseDTO> result = usuarioService.getAllUsers();

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetById_WhenMissing_ThrowsNotFound() {
        when(usuarioRepository.findByIdUsuarioAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> usuarioService.getById(99));
    }

    @Test
    void testCreate_SavesAndReturnsUser() {
        UsuarioRequestDTO request = new UsuarioRequestDTO(
                "Carlo", "Ayala", "carlo", "password123", RolUsuario.ADMIN);
        when(usuarioRepository.findByUsername("carlo")).thenReturn(Optional.empty());
        when(usuarioMapper.toEntity(request)).thenReturn(usuario);
        when(usuarioRepository.save(usuario)).thenReturn(usuario);
        when(usuarioMapper.toDTO(usuario)).thenReturn(responseDTO);

        UsuarioResponseDTO result = usuarioService.create(request);

        assertEquals(responseDTO, result);
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void testCreate_WhenUsernameExists_ThrowsConflictAndDoesNotSave() {
        UsuarioRequestDTO request = new UsuarioRequestDTO(
                "Carlo", "Ayala", "carlo", "password123", RolUsuario.ADMIN);
        when(usuarioRepository.findByUsername("carlo")).thenReturn(Optional.of(usuario));

        assertThrows(ResourceAlreadyExistsException.class, () -> usuarioService.create(request));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testUpdate_WhenUsernameUnchanged_AllowsUpdate() {
        UsuarioUpdateDTO update = new UsuarioUpdateDTO(
                "Carlos", null, "carlo", null, null);
        when(usuarioRepository.findByIdUsuarioAndActivoTrue(1)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByUsernameAndIdUsuarioNot("carlo", 1)).thenReturn(false);
        when(usuarioRepository.save(usuario)).thenReturn(usuario);
        when(usuarioMapper.toDTO(usuario)).thenReturn(responseDTO);

        UsuarioResponseDTO result = usuarioService.update(1, update);

        assertEquals("Carlos", usuario.getNombreUsuario());
        assertEquals(responseDTO, result);
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void testUpdate_WhenUsernameBelongsToAnotherUser_ThrowsConflict() {
        UsuarioUpdateDTO update = new UsuarioUpdateDTO(
                null, null, "otro", null, null);
        when(usuarioRepository.findByIdUsuarioAndActivoTrue(1)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByUsernameAndIdUsuarioNot("otro", 1)).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> usuarioService.update(1, update));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testUpdate_WhenPasswordProvided_EncodesPassword() {
        UsuarioUpdateDTO update = new UsuarioUpdateDTO(
                null, null, null, "new-password", null);
        when(usuarioRepository.findByIdUsuarioAndActivoTrue(1)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.encode("new-password")).thenReturn("new-encoded-password");
        when(usuarioRepository.save(usuario)).thenReturn(usuario);
        when(usuarioMapper.toDTO(usuario)).thenReturn(responseDTO);

        usuarioService.update(1, update);

        assertEquals("new-encoded-password", usuario.getPasswordHash());
        verify(passwordEncoder).encode("new-password");
    }

    @Test
    void testUpdate_WhenUserMissing_ThrowsNotFound() {
        when(usuarioRepository.findByIdUsuarioAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> usuarioService.update(99, new UsuarioUpdateDTO()));
    }

    @Test
    void testDelete_SoftDeletesUser() {
        when(usuarioRepository.findByIdUsuarioAndActivoTrue(1)).thenReturn(Optional.of(usuario));

        usuarioService.delete(1);

        assertFalse(usuario.isActivo());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void testDelete_WhenUserMissing_ThrowsNotFound() {
        when(usuarioRepository.findByIdUsuarioAndActivoTrue(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> usuarioService.delete(99));
        verify(usuarioRepository, never()).save(any());
    }
}
