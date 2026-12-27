package com.api.gestionInventario.service;

import java.util.List;

import com.api.gestionInventario.dto.response.MovimientoInventarioResponseDTO;
import com.api.gestionInventario.model.Enums.TipoMovimiento;

public interface MovimientoInventarioService {

    List<MovimientoInventarioResponseDTO> get(Integer idProducto, Integer idUsuario, TipoMovimiento tipo);

    MovimientoInventarioResponseDTO getById(Integer id);

}
