package com.api.gestionInventario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.api.gestionInventario.config.TestSecurityConfig;
import com.api.gestionInventario.dto.request.UsuarioRequestDTO;
import com.api.gestionInventario.dto.request.UsuarioUpdateDTO;
import com.api.gestionInventario.dto.response.UsuarioResponseDTO;
import com.api.gestionInventario.model.Enums.RolUsuario;
import com.api.gestionInventario.service.impl.UsuarioServiceImpl;

@WebMvcTest(UsuarioController.class)
@Import(TestSecurityConfig.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioServiceImpl usuarioService;

    private UsuarioResponseDTO usuarioResponse;

    @BeforeEach
    void setUp() {
        usuarioResponse = UsuarioResponseDTO.builder()
                .idUsuario(1)
                .nombre("Carlo")
                .apellido("Ayala")
                .username("carlo")
                .rol(RolUsuario.ADMIN)
                .build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllUsers_Admin_Returns200AndJson() throws Exception {
        when(usuarioService.getAllUsers()).thenReturn(List.of(usuarioResponse));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idUsuario").value(1))
                .andExpect(jsonPath("$[0].username").value("carlo"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetById_Admin_Returns200AndJson() throws Exception {
        when(usuarioService.getById(1)).thenReturn(usuarioResponse);

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUsuario").value(1))
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreate_Admin_Returns201() throws Exception {
        when(usuarioService.create(any(UsuarioRequestDTO.class))).thenReturn(usuarioResponse);

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreUsuario": "Carlo",
                                  "apellidoUsuario": "Ayala",
                                  "username": "carlo",
                                  "password": "password123",
                                  "rol": "ADMIN"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUsuario").value(1))
                .andExpect(jsonPath("$.username").value("carlo"));

        verify(usuarioService).create(any(UsuarioRequestDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreate_InvalidRequest_Returns400() throws Exception {
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreUsuario": " ",
                                  "apellidoUsuario": "Ayala",
                                  "username": "carlo",
                                  "password": "password123",
                                  "rol": "ADMIN"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(usuarioService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdate_Admin_Returns200() throws Exception {
        UsuarioResponseDTO updatedResponse = UsuarioResponseDTO.builder()
                .idUsuario(1)
                .nombre("Carlos")
                .apellido("Ayala")
                .username("carlo")
                .rol(RolUsuario.ADMIN)
                .build();
        when(usuarioService.update(any(Integer.class), any(UsuarioUpdateDTO.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreUsuario": "Carlos"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Carlos"));

        verify(usuarioService).update(any(Integer.class), any(UsuarioUpdateDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDelete_Admin_Returns204() throws Exception {
        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isNoContent());

        verify(usuarioService).delete(1);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testOperatorCannotAccessUserEndpoints() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreUsuario": "Carlo",
                                  "apellidoUsuario": "Ayala",
                                  "username": "carlo",
                                  "password": "password123",
                                  "rol": "ADMIN"
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void testUnauthenticatedRequest_Returns401() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }
}
