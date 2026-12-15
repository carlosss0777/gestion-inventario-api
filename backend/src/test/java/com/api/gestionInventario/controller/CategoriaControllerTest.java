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
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.api.gestionInventario.config.TestSecurityConfig;
import com.api.gestionInventario.dto.request.CategoriaRequestDTO;
import com.api.gestionInventario.dto.request.CategoriaUpdateDTO;
import com.api.gestionInventario.dto.response.CategoriaResponseDTO;
import com.api.gestionInventario.service.impl.CategoriaServiceImpl;

@WebMvcTest(CategoriaController.class)
@Import(TestSecurityConfig.class)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoriaServiceImpl categoriaService;

    private CategoriaResponseDTO categoriaResponse;

    @BeforeEach
    void setUp() {
        categoriaResponse = new CategoriaResponseDTO(
                1, 
                "Electrónica", 
                "Dispositivos"
        );
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetAll_Returns200AndJson() throws Exception {
        when(categoriaService.getAll()).thenReturn(List.of(categoriaResponse));

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idCategoria").value(1))
                .andExpect(jsonPath("$[0].nombreCategoria").value("Electrónica"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetCategoria_Returns200AndJson() throws Exception {
        when(categoriaService.getById(1)).thenReturn(categoriaResponse);

        mockMvc.perform(get("/api/categorias/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCategoria").value(1))
                .andExpect(jsonPath("$.nombreCategoria").value("Electrónica"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreate_Admin_Returns201() throws Exception {
        when(categoriaService.create(any(CategoriaRequestDTO.class))).thenReturn(categoriaResponse);

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCategoria": "Electrónica",
                                  "descripcion": "Dispositivos"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCategoria").value(1))
                .andExpect(jsonPath("$.nombreCategoria").value("Electrónica"));

        verify(categoriaService).create(any(CategoriaRequestDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateCategoria_WithoutNombre_Returns400() throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCategoria": "   ",
                                  "descripcion": "Dispositivos"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoriaService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateCategoria_Admin_Returns200() throws Exception {
        CategoriaResponseDTO categoria = new CategoriaResponseDTO(1, "Tecnología", "Dispositivos");
        when(categoriaService.update(any(Integer.class), any(CategoriaUpdateDTO.class))).thenReturn(categoria);

        mockMvc.perform(put("/api/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCategoria": "Tecnología",
                                  "descripcion": "Dispositivos"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCategoria").value("Tecnología"));

        verify(categoriaService).update(any(Integer.class), any(CategoriaUpdateDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteCategoria_Admin_Returns204() throws Exception {
        mockMvc.perform(delete("/api/categorias/1"))
                .andExpect(status().isNoContent());

        verify(categoriaService).delete(1);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testOperadorCannotModifyCategorias() throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCategoria": "Electrónica",
                                  "descripcion": "Dispositivos"
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCategoria": "Tecnología",
                                  "descripcion": "Dispositivos"
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/categorias/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(categoriaService);
    }

    @Test
    void usuarioNotAutenticated_Returns401() throws Exception {
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isUnauthorized());
    }
}
