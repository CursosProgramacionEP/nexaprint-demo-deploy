package com.nexaprint.backend;

import com.nexaprint.backend.entity.Usuario;
import com.nexaprint.backend.enums.Rol;
import com.nexaprint.backend.repository.UsuarioRepository;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("postgres")
@Transactional
class RegistroUsuarioPostgresTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    @Test
    void registrarDosVecesElMismoCorreoDevuelveConflictoYConservaLaPrimeraCuenta() throws Exception {
        String email = "registro-" + UUID.randomUUID() + "@example.test";
        String datos = "{\"nombreCompleto\":\"Cliente nuevo\",\"email\":\"" + email
            + "\",\"password\":\"Clave2026!\",\"rol\":\"ADMIN\"}";

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(datos))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("CLIENTE"));
        var original = usuarios.findByEmail(email).orElseThrow();
        var id = original.getId();
        var hashOriginal = original.getPasswordHash();
        assertTrue(encoder.matches("Clave2026!", original.getPasswordHash()));
        assertNotEquals("Clave2026!", original.getPasswordHash());

        String duplicado = datos.replace("Cliente nuevo", "Cuenta duplicada")
            .replace("Clave2026!", "OtraClave2026!");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(duplicado))
            .andExpect(status().isConflict());

        var conservado = usuarios.findByEmail(email).orElseThrow();
        assertEquals(id, conservado.getId());
        assertEquals("Cliente nuevo", conservado.getNombreCompleto());
        assertEquals(Rol.CLIENTE, conservado.getRol());
        assertEquals(hashOriginal, conservado.getPasswordHash());
    }

    @Test
    void postgresImpideDuplicadosAunqueSeOmitaLaValidacionDelServicio() {
        String email = "unico-" + UUID.randomUUID() + "@example.test";
        usuarios.saveAndFlush(Usuario.builder().nombreCompleto("Primer cliente").email(email)
            .passwordHash("hash-exclusivo-prueba").rol(Rol.CLIENTE).build());
        assertThrows(DataIntegrityViolationException.class, () ->
            usuarios.saveAndFlush(Usuario.builder().nombreCompleto("Segundo cliente").email(email)
                .passwordHash("otro-hash-exclusivo-prueba").rol(Rol.CLIENTE).build()));
    }
}
