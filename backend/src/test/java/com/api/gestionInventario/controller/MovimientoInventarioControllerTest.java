package com.api.gestionInventario.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.api.gestionInventario.config.TestSecurityConfig;
import com.api.gestionInventario.dto.response.MovimientoInventarioResponseDTO;
import com.api.gestionInventario.model.Enums.TipoMovimiento;
import com.api.gestionInventario.model.Enums.TipoOrigen;
import com.api.gestionInventario.service.impl.MovimientoInventarioServiceImpl;

@WebMvcTest(MovimientoInventarioController.class)
@Import(TestSecurityConfig.class)
class MovimientoInventarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovimientoInventarioServiceImpl service;

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGet_WithFilters_Returns200AndJson() throws Exception {
        MovimientoInventarioResponseDTO response = MovimientoInventarioResponseDTO.builder()
                .idMovimiento(7)
                .idProducto(2)
                .nombreProducto("Teclado")
                .usuario("Carlo Ayala")
                .idVenta(10)
                .tipoMovimiento(TipoMovimiento.SALIDA)
                .tipoOrigen(TipoOrigen.VENTA)
                .cantidad(2)
                .build();
        when(service.get(2, 5, TipoMovimiento.SALIDA)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/movimientos")
                        .param("producto", "2")
                        .param("usuario", "5")
                        .param("tipo", "SALIDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idMovimiento").value(7))
                .andExpect(jsonPath("$[0].idProducto").value(2))
                .andExpect(jsonPath("$[0].idVenta").value(10))
                .andExpect(jsonPath("$[0].tipoMovimiento").value("SALIDA"));

        verify(service).get(2, 5, TipoMovimiento.SALIDA);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGet_WithoutFilters_PassesNullFilters() throws Exception {
        when(service.get(null, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/movimientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(service).get(null, null, null);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGet_InvalidTipo_Returns400() throws Exception {
        mockMvc.perform(get("/api/movimientos").param("tipo", "INVALIDO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST_PARAMETER"));

        verifyNoInteractions(service);
    }
}
