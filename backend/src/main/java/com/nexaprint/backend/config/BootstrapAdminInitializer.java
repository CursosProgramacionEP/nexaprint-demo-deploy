package com.nexaprint.backend.config;

import com.nexaprint.backend.entity.Usuario;
import com.nexaprint.backend.enums.Rol;
import com.nexaprint.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.bootstrap.enabled", havingValue = "true")
@RequiredArgsConstructor
public class BootstrapAdminInitializer implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    @Value("${app.bootstrap.email:}")
    private String email;
    @Value("${app.bootstrap.password:}")
    private String password;

    /**
     * Crea el primer administrador solo si se habilita la inicialización y todavía no existe uno activo.
     *
     * @param args argumentos de inicio
     * @throws IllegalStateException si faltan credenciales válidas o el correo ya pertenece a otra cuenta
     * @author Grupo 07
     */
    @Override
    @Transactional
    public void run(String... args) {
        if (usuarios.countByRolAndActivoTrue(Rol.ADMIN) > 0) return;
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") || password.length() < 12)
            throw new IllegalStateException("Configura BOOTSTRAP_ADMIN_EMAIL y una clave de al menos 12 caracteres");
        if (usuarios.existsByEmail(email))
            throw new IllegalStateException("El correo inicial ya existe. Usa un correo nuevo; no se eleva una cuenta publica");
        usuarios.save(Usuario.builder().email(email).nombreCompleto("Administrador")
            .rol(Rol.ADMIN).passwordHash(encoder.encode(password)).build());
    }
}

