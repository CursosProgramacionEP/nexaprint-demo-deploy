package com.nexaprint.backend;

import com.nexaprint.backend.entity.*;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.repository.*;
import com.nexaprint.backend.util.JwtUtil;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Tag("postgres")
class HistorialProduccionPostgresTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired TrabajoRepository trabajos;
    @Autowired ImpresoraRepository impresoras;
    @Autowired EventoProduccionRepository eventos;
    @Autowired JwtUtil jwt;
    Usuario admin, operador, cliente;
    Impresora impresora;
    Trabajo trabajo;

    @BeforeEach void preparar() {
        admin = usuario(Rol.ADMIN);
        operador = usuario(Rol.OPERADOR);
        cliente = usuario(Rol.CLIENTE);
        impresora = impresoras.saveAndFlush(Impresora.builder().nombre("Impresora " + UUID.randomUUID())
            .modelo("Modelo de prueba").tipo(TipoImpresora.FDM).estado(EstadoImpresora.DISPONIBLE).build());
        trabajo = trabajos.saveAndFlush(Trabajo.builder().titulo("Historial " + UUID.randomUUID())
            .cliente(cliente).operador(operador).impresora(impresora)
            .estado(EstadoTrabajo.PENDIENTE).build());
    }

    @AfterEach void limpiar() {
        eventos.deleteAll(eventos.findByTrabajoIdOrderByFechaAscIdAsc(trabajo.getId()));
        trabajos.deleteById(trabajo.getId());
        impresoras.deleteById(impresora.getId());
        usuarios.deleteAll(List.of(admin, operador, cliente));
    }

    Usuario usuario(Rol rol) {
        return usuarios.saveAndFlush(Usuario.builder().nombreCompleto(rol.name())
            .email(UUID.randomUUID() + "@historial.test").passwordHash("solo-prueba").rol(rol).build());
    }

    String token(Usuario usuario) {
        return "Bearer " + jwt.generateToken(usuario.getEmail(), usuario.getRol().name());
    }

    @Test void persisteYConsultaElHistorialYUnaTransicionRechazadaNoCreaEventos() throws Exception {
        String ruta = "/api/trabajos/" + trabajo.getId();
        mvc.perform(put(ruta + "/estado").header("Authorization", token(admin))
                .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"EN_PROCESO\"}"))
            .andExpect(status().isOk());

        assertEquals(1, eventos.findByTrabajoIdOrderByFechaAscIdAsc(trabajo.getId()).size());
        mvc.perform(get(ruta + "/historial").header("Authorization", token(admin)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].accion").value("CAMBIO_ESTADO"))
            .andExpect(jsonPath("$[0].nombreResponsable").value("ADMIN"))
            .andExpect(jsonPath("$[0].valorNuevo").value("EN_PROCESO"));

        mvc.perform(put(ruta + "/estado").header("Authorization", token(admin))
                .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"PENDIENTE\"}"))
            .andExpect(status().isConflict());
        assertEquals(1, eventos.findByTrabajoIdOrderByFechaAscIdAsc(trabajo.getId()).size());
    }
}
