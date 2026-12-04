package com.api.gestionInventario.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import com.api.gestionInventario.auth.dto.LoginRequestDTO;
import com.api.gestionInventario.auth.dto.LoginResponseDTO;
import com.api.gestionInventario.model.Usuario;
import com.api.gestionInventario.security.jwt.JwtService;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponseDTO login(LoginRequestDTO req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));

        Usuario usuario = (Usuario) auth.getPrincipal();

        String token = jwtService.generateToken(usuario);
        return new LoginResponseDTO(token, usuario.getUsername(), usuario.getRol().name());
    }
}
