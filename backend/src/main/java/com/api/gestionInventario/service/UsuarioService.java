package com.api.gestionInventario.service;

import java.util.List;

import com.api.gestionInventario.dto.request.UsuarioRequestDTO;
import com.api.gestionInventario.dto.request.UsuarioUpdateDTO;
import com.api.gestionInventario.dto.response.UsuarioResponseDTO;

public interface UsuarioService {
    
    List<UsuarioResponseDTO> getAllUsers();

    UsuarioResponseDTO getById(Integer id);

    UsuarioResponseDTO create(UsuarioRequestDTO dto);

    UsuarioResponseDTO update(Integer id, UsuarioUpdateDTO dto);

    void delete(Integer id);

}
