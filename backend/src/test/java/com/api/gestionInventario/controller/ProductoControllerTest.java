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

import java.math.BigDecimal;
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
import com.api.gestionInventario.dto.request.ProductoRequestDTO;
import com.api.gestionInventario.dto.request.ProductoUpdateDTO;
import com.api.gestionInventario.dto.response.ProductoResponseDTO;
import com.api.gestionInventario.model.Enums.NivelStock;
import com.api.gestionInventario.service.impl.ProductoServiceImpl;

@WebMvcTest(ProductoController.class)
@Import(TestSecurityConfig.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoServiceImpl productoService;

    private ProductoResponseDTO productoResponse;

    @BeforeEach
    void setUp() {
        productoResponse = ProductoResponseDTO.builder()
                .idProducto(1)
                .nombreProducto("Teclado")
                .categoria("Electrónica")
                .precio(new BigDecimal("25.50"))
                .stockActual(8)
                .stockMinimo(3)
                .nivelStock(NivelStock.NORMAL)
                .descripcion("Teclado mecánico")
                .build();
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetAll_Returns200AndJson() throws Exception {
        when(productoService.getAll()).thenReturn(List.of(productoResponse));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idProducto").value(1))
                .andExpect(jsonPath("$[0].nombreProducto").value("Teclado"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetById_Returns200AndJson() throws Exception {
        when(productoService.getById(1)).thenReturn(productoResponse);

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreProducto").value("Teclado"))
                .andExpect(jsonPath("$.stockActual").value(8));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetLowStock_Returns200AndJson() throws Exception {
        when(productoService.consultarStockBajo()).thenReturn(List.of(productoResponse));

        mockMvc.perform(get("/api/productos/stock-bajo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idProducto").value(1));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testCreate_Operator_Returns201() throws Exception {
        when(productoService.create(any(ProductoRequestDTO.class))).thenReturn(productoResponse);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idCategoria": 1,
                                  "nombreProducto": "Teclado",
                                  "precio": 25.50,
                                  "stock": 8,
                                  "stockMinimo": 3,
                                  "descripcion": "Teclado mecánico"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idProducto").value(1))
                .andExpect(jsonPath("$.stockActual").value(8));

        verify(productoService).create(any(ProductoRequestDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreate_InvalidRequest_Returns400() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idCategoria": 1,
                                  "nombreProducto": "Teclado",
                                  "precio": -1
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productoService);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testUpdate_Operator_Returns200() throws Exception {
        when(productoService.update(any(Integer.class), any(ProductoUpdateDTO.class)))
                .thenReturn(productoResponse);

        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreProducto": "Teclado"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreProducto").value("Teclado"));

        verify(productoService).update(any(Integer.class), any(ProductoUpdateDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDelete_Admin_Returns204() throws Exception {
        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());

        verify(productoService).delete(1);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testOperatorCannotDeleteProduct() throws Exception {
        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productoService);
    }

    @Test
    void testUnauthenticatedRequest_Returns401() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized());
    }
}
