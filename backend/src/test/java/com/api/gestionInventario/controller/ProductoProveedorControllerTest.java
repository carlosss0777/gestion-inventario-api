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
import com.api.gestionInventario.dto.request.ProductoProveedorRequestDTO;
import com.api.gestionInventario.dto.request.ProductoProveedorUpdateDTO;
import com.api.gestionInventario.dto.response.ProductoProveedorResponseDTO;
import com.api.gestionInventario.service.impl.ProductoProveedorServiceImpl;

@WebMvcTest(ProductoProveedorController.class)
@Import(TestSecurityConfig.class)
class ProductoProveedorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoProveedorServiceImpl productoProveedorService;

    private ProductoProveedorResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        responseDTO = ProductoProveedorResponseDTO.builder()
                .idProductoProveedor(3)
                .producto("Teclado")
                .proveedor("Distribuidora Central")
                .precioCompra(new BigDecimal("15.00"))
                .build();
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetAll_Returns200AndJson() throws Exception {
        when(productoProveedorService.getAll()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/productos-proveedores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].producto").value("Teclado"))
                .andExpect(jsonPath("$[0].proveedor").value("Distribuidora Central"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetById_Returns200AndJson() throws Exception {
        when(productoProveedorService.getById(3)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/productos-proveedores/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProductoProveedor").value(3))
                .andExpect(jsonPath("$.precioCompra").value(15.00));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetProductsByProvider_Returns200() throws Exception {
        when(productoProveedorService.getProductosPorProveedor(2)).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/productos-proveedores/proveedor/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].producto").value("Teclado"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testGetProvidersByProduct_Returns200() throws Exception {
        when(productoProveedorService.getProveedoresPorProducto(1)).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/productos-proveedores/producto/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].proveedor").value("Distribuidora Central"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testCreate_Operator_Returns201() throws Exception {
        when(productoProveedorService.create(any(ProductoProveedorRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/productos-proveedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idProducto": 1,
                                  "idProveedor": 2,
                                  "precioCompra": 15.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idProductoProveedor").value(3))
                .andExpect(jsonPath("$.precioCompra").value(15.00));

        verify(productoProveedorService).create(any(ProductoProveedorRequestDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreate_InvalidRequest_Returns400() throws Exception {
        mockMvc.perform(post("/api/productos-proveedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idProducto": 0,
                                  "idProveedor": 2,
                                  "precioCompra": -1
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productoProveedorService);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testUpdate_Operator_Returns200() throws Exception {
        ProductoProveedorResponseDTO updatedResponse = ProductoProveedorResponseDTO.builder()
                .idProductoProveedor(3)
                .producto("Teclado")
                .proveedor("Distribuidora Central")
                .precioCompra(new BigDecimal("17.25"))
                .build();
        when(productoProveedorService.update(any(Integer.class), any(ProductoProveedorUpdateDTO.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/productos-proveedores/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "precioCompra": 17.25
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precioCompra").value(17.25));

        verify(productoProveedorService).update(
                any(Integer.class), any(ProductoProveedorUpdateDTO.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDelete_Admin_Returns204() throws Exception {
        mockMvc.perform(delete("/api/productos-proveedores/3"))
                .andExpect(status().isNoContent());

        verify(productoProveedorService).delete(3);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void testOperatorCannotDeleteAssociation() throws Exception {
        mockMvc.perform(delete("/api/productos-proveedores/3"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productoProveedorService);
    }

    @Test
    void testUnauthenticatedRequest_Returns401() throws Exception {
        mockMvc.perform(get("/api/productos-proveedores"))
                .andExpect(status().isUnauthorized());
    }
}
