package com.api.gestionInventario.security.bootstrap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.api.gestionInventario.model.Usuario;
import com.api.gestionInventario.model.Enums.RolUsuario;
import com.api.gestionInventario.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
@Component 
@RequiredArgsConstructor 
public class AdminInicialRunner implements CommandLineRunner {
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;

        repo.save(Usuario.builder()
                .nombreUsuario("Carlos")
                .apellidoUsuario("Ayala")
                .username(adminUsername)
                .passwordHash(encoder.encode(adminPassword))
                .rol(RolUsuario.ADMIN)
                .build());
    }
}
