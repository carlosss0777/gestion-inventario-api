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
import com.api.gestionInventario.dto.request.ProveedorRequestDTO;
import com.api.gestionInventario.dto.request.ProveedorUpdateDTO;
import com.api.gestionInventario.dto.response.ProveedorResponseDTO;
import com.api.gestionInventario.service.impl.ProveedorServiceImpl;

@WebMvcTest(ProveedorController.class)
@Import(TestSecurityConfig.class)
class ProveedorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProveedorServiceImpl proveedorService;

    private ProveedorResponseDTO proveedorResponse;

    @BeforeEach
    void setUp() {
        proveedorResponse = new ProveedorResponseDTO(
                1, "Distribuidora Central", "ventas@central.com", "22223333", "San Salvador");
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetAll_Returns200AndJson() throws Exception {
        when(proveedorService.getAll()).thenReturn(List.of(proveedorResponse));

        mockMvc.perform(get("/api/proveedores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idProveedor").value(1))
                .andExpect(jsonPath("$[0].nombreProveedor").value("Distribuidora Central"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetById_Returns200AndJson() throws Exception {
        when(proveedorService.getById(1)).thenReturn(proveedorResponse);

        mockMvc.perform(get("/api/proveedores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProveedor").value(1))
                .andExpect(jsonPath("$.correo").value("ventas@central.com"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreate_Admin_Returns201() throws Exception {
        when(proveedorService.create(any(ProveedorRequestDTO.class))).thenReturn(proveedorResponse);

        mockMvc.perform(post("/api/proveedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreProveedor": "Distribuidora Central",
                                  "correo": "ventas@central.com",
                                  "telefono": "22223333",
                                  "direccion": "San Salvador"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idProveedor").value(1))
                .andExpect(jsonPath("$.nombreProveedor").value("Distribuidora Central"));

        verify(proveedorService).create(any(ProveedorRequestDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreate_InvalidEmail_Returns400() throws Exception {
        mockMvc.perform(post("/api/proveedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreProveedor": "Distribuidora Central",
                                  "correo": "correo-invalido",
                                  "telefono": "22223333",
                                  "direccion": "San Salvador"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(proveedorService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdate_Admin_Returns200() throws Exception {
        ProveedorResponseDTO updatedResponse = new ProveedorResponseDTO(
                1, "Distribuidora Nueva", "ventas@central.com", "22223333", "San Salvador");
        when(proveedorService.update(any(Integer.class), any(ProveedorUpdateDTO.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/proveedores/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreProveedor": "Distribuidora Nueva"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreProveedor").value("Distribuidora Nueva"));

        verify(proveedorService).update(any(Integer.class), any(ProveedorUpdateDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDelete_Admin_Returns204() throws Exception {
        mockMvc.perform(delete("/api/proveedores/1"))
                .andExpect(status().isNoContent());

        verify(proveedorService).delete(1);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testOperatorCannotModifyProviders() throws Exception {
        mockMvc.perform(post("/api/proveedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreProveedor": "Distribuidora Central",
                                  "correo": "ventas@central.com",
                                  "telefono": "22223333",
                                  "direccion": "San Salvador"
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/proveedores/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreProveedor": "Distribuidora Nueva"
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/proveedores/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(proveedorService);
    }

    @Test
    void testUnauthenticatedRequest_Returns401() throws Exception {
        mockMvc.perform(get("/api/proveedores"))
                .andExpect(status().isUnauthorized());
    }
}
