package com.api.gestionInventario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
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
import com.api.gestionInventario.dto.request.VentaRequestDTO;
import com.api.gestionInventario.dto.response.VentaResponseDTO;
import com.api.gestionInventario.model.Enums.EstadoVenta;
import com.api.gestionInventario.service.impl.VentaServiceImpl;

@WebMvcTest(VentaController.class)
@Import(TestSecurityConfig.class)
class VentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VentaServiceImpl ventaService;

    private VentaResponseDTO ventaResponse;

    @BeforeEach
    void setUp() {
        ventaResponse = VentaResponseDTO.builder()
                .idVenta(10)
                .vendedor("Carlo Ayala")
                .cliente("Cliente de mostrador")
                .estado(EstadoVenta.COMPLETADA)
                .total(new BigDecimal("5.00"))
                .build();
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetAll_Operator_Returns200AndJson() throws Exception {
        when(ventaService.getAll()).thenReturn(List.of(ventaResponse));

        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idVenta").value(10))
                .andExpect(jsonPath("$[0].cliente").value("Cliente de mostrador"))
                .andExpect(jsonPath("$[0].estado").value("COMPLETADA"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetById_Admin_Returns200AndJson() throws Exception {
        when(ventaService.getById(10)).thenReturn(ventaResponse);

        mockMvc.perform(get("/api/ventas/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVenta").value(10))
                .andExpect(jsonPath("$.total").value(5.00));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetByEstado_ValidEstado_Returns200AndJson() throws Exception {
        when(ventaService.getByEstado(EstadoVenta.ANULADA)).thenReturn(List.of(ventaResponse));

        mockMvc.perform(get("/api/ventas/estado").param("estado", "ANULADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idVenta").value(10));

        verify(ventaService).getByEstado(eq(EstadoVenta.ANULADA));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetByEstado_InvalidEstado_Returns400() throws Exception {
        mockMvc.perform(get("/api/ventas/estado").param("estado", "INVALIDO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST_PARAMETER"));

        verifyNoInteractions(ventaService);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testAnularVenta_Operator_Returns204() throws Exception {
        mockMvc.perform(put("/api/ventas/anular/10"))
                .andExpect(status().isNoContent());

        verify(ventaService).anularVenta(10);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testCreate_Operator_Returns201() throws Exception {
        when(ventaService.create(any(VentaRequestDTO.class))).thenReturn(ventaResponse);

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCliente": "Cliente de mostrador",
                                  "motivo": "Venta de prueba",
                                  "detalles": [
                                    {
                                      "idProducto": 2,
                                      "cantidad": 2
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idVenta").value(10))
                .andExpect(jsonPath("$.total").value(5.00));

        verify(ventaService).create(any(VentaRequestDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreate_Admin_Returns201() throws Exception {
        when(ventaService.create(any(VentaRequestDTO.class))).thenReturn(ventaResponse);

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCliente": "Cliente de mostrador",
                                  "detalles": [
                                    {
                                      "idProducto": 2,
                                      "cantidad": 1
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        verify(ventaService).create(any(VentaRequestDTO.class));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testCreate_EmptyDetails_Returns400() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCliente": "Cliente de mostrador",
                                  "detalles": []
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ventaService);
    }

    @Test
    void testUnauthenticatedRequest_Returns401() throws Exception {
        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isUnauthorized());
    }
}
