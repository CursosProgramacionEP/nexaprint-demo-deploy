package com.nexaprint.backend.service.impl;

import com.nexaprint.backend.dto.request.LoginRequest;
import com.nexaprint.backend.dto.request.RegisterRequest;
import com.nexaprint.backend.dto.response.AuthResponse;
import com.nexaprint.backend.entity.Usuario;
import com.nexaprint.backend.enums.Rol;
import com.nexaprint.backend.exception.EmailYaRegistradoException;
import com.nexaprint.backend.repository.UsuarioRepository;
import com.nexaprint.backend.service.AuthService;
import com.nexaprint.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    /**
     * Registra un cliente, almacena su contraseña con BCrypt y emite su token de acceso.
     *
     * @param request datos validados de la operación
     * @return datos públicos de la cuenta y token JWT
     * @throws EmailYaRegistradoException si el correo ya pertenece a una cuenta
     * @author Grupo 07
     */
    @Override
    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new EmailYaRegistradoException("Ya existe una cuenta con el email: " + request.getEmail());
        }

        Usuario usuario = Usuario.builder()
                .nombreCompleto(request.getNombreCompleto())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .rol(Rol.CLIENTE)
                .build();

        usuarioRepository.save(usuario);

        String token = jwtUtil.generateToken(usuario.getEmail(), usuario.getRol().name());

        return AuthResponse.builder()
                .token(token)
                .nombreCompleto(usuario.getNombreCompleto())
                .email(usuario.getEmail())
                .rol(usuario.getRol().name())
                .build();
    }

    /**
     * Autentica las credenciales y emite un JWT con el rol y la versión de sesión actuales.
     *
     * @param request datos validados de la operación
     * @return perfil de acceso y token JWT
     * @throws org.springframework.security.core.AuthenticationException si las credenciales son inválidas o la cuenta está desactivada
     * @author Grupo 07
     */
    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String token = jwtUtil.generateToken(usuario.getEmail(), usuario.getRol().name());

        return AuthResponse.builder()
                .token(token)
                .nombreCompleto(usuario.getNombreCompleto())
                .email(usuario.getEmail())
                .rol(usuario.getRol().name())
                .build();
    }
}
