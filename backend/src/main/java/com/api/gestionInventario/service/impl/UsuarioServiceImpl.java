package com.api.gestionInventario.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.gestionInventario.dto.request.UsuarioRequestDTO;
import com.api.gestionInventario.dto.request.UsuarioUpdateDTO;
import com.api.gestionInventario.dto.response.UsuarioResponseDTO;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.UsuarioMapper;
import com.api.gestionInventario.model.Usuario;
import com.api.gestionInventario.repository.UsuarioRepository;
import com.api.gestionInventario.service.UsuarioService;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class UsuarioServiceImpl implements UsuarioService{

    private final PasswordEncoder passwordEncoder;
    private final UsuarioRepository repository;
    private final UsuarioMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> getAllUsers() {

        return repository.findByActivoTrue().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO getById(Integer id) {
        
        Usuario usuario = repository.findByIdUsuarioAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));

        return mapper.toDTO(usuario);
    }

    @Override
    @Transactional
    public UsuarioResponseDTO create(UsuarioRequestDTO dto) {
        
        if(repository.findByUsername(dto.getUsername()).isPresent()){
            throw new ResourceAlreadyExistsException("Ya existe un usuario con el username: " + dto.getUsername());
        }

        Usuario usuario = mapper.toEntity(dto);

        Usuario guardado = repository.save(usuario);

        return mapper.toDTO(guardado);
    }

    @Override
    @Transactional 
    public UsuarioResponseDTO update(Integer id, UsuarioUpdateDTO dto) {
        
        Usuario usuario = repository.findByIdUsuarioAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));

        if(dto.getNombreUsuario() != null){
            usuario.setNombreUsuario(dto.getNombreUsuario());
        }
        if(dto.getApellidoUsuario() != null){
            usuario.setApellidoUsuario(dto.getApellidoUsuario());
        }
        if(dto.getUsername() != null){
            if(repository.existsByUsernameAndIdUsuarioNot(dto.getUsername(), usuario.getIdUsuario())){
                throw new ResourceAlreadyExistsException("Ya existe un usuario con el username: " + dto.getUsername());
            }

            usuario.setUsername(dto.getUsername());
        }
        if(dto.getPassword() != null){
            usuario.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }
        if(dto.getRol() != null){
            usuario.setRol(dto.getRol());
        }

        Usuario actualizado = repository.save(usuario);

        return mapper.toDTO(actualizado);
    }

    @Override
    @Transactional 
    public void delete(Integer id) {
        
        Usuario usuario = repository.findByIdUsuarioAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));

        usuario.setActivo(false);

        repository.save(usuario);
    }

    
}
