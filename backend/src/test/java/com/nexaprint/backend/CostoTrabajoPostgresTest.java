package com.nexaprint.backend;

import com.nexaprint.backend.entity.*;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.repository.*;
import com.nexaprint.backend.util.JwtUtil;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Tag("postgres")
class CostoTrabajoPostgresTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired TrabajoRepository trabajos;
    @Autowired ConsumoTrabajoRepository consumos;
    @Autowired JwtUtil jwt;
    Usuario admin, operador, ajeno, cliente;
    Trabajo trabajo;

    @BeforeEach void preparar() {
        admin = usuario(Rol.ADMIN);
        operador = usuario(Rol.OPERADOR);
        ajeno = usuario(Rol.OPERADOR);
        cliente = usuario(Rol.CLIENTE);
        trabajo = trabajos.saveAndFlush(Trabajo.builder().titulo("Costos " + UUID.randomUUID())
            .cliente(cliente).operador(operador).estado(EstadoTrabajo.EN_PROCESO).build());
    }

    @AfterEach void limpiar() {
        consumos.deleteAll(consumos.findByTrabajoIdOrderByFechaDescIdDesc(trabajo.getId()));
        trabajos.deleteById(trabajo.getId());
        usuarios.deleteAll(List.of(admin, operador, ajeno, cliente));
    }

    Usuario usuario(Rol rol) {
        return usuarios.saveAndFlush(Usuario.builder().nombreCompleto(rol.name())
            .email(UUID.randomUUID() + "@costos.test").passwordHash("solo-prueba").rol(rol).build());
    }

    String token(Usuario usuario) {
        return "Bearer " + jwt.generateToken(usuario.getEmail(), usuario.getRol().name());
    }

    ConsumoTrabajo consumo(String nombre, BigDecimal cantidad, BigDecimal precio) {
        return consumos.saveAndFlush(ConsumoTrabajo.builder().trabajoId(trabajo.getId())
            .tituloTrabajo(trabajo.getTitulo()).insumoId(10L).nombreInsumo(nombre)
            .unidadMedida("GRAMOS").cantidad(cantidad).costoUnitario(precio)
            .movimientoId(Math.abs(UUID.randomUUID().getLeastSignificantBits()))
            .usuarioId(operador.getId()).nombreUsuario("Operador")
            .motivo("Prueba").fecha(LocalDateTime.now()).build());
    }

    @Test void listarDetalleConservaCostosHistoricosYMarcaPreciosPendientes() throws Exception {
        consumo("PLA histórico", new BigDecimal("2.5"), new BigDecimal("4.0000"));
        consumo("Resina sin precio", BigDecimal.ONE, null);

        mvc.perform(get("/api/trabajos/" + trabajo.getId() + "/costos-materiales")
                .header("Authorization", token(admin)).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.materiales.length()").value(2))
            .andExpect(jsonPath("$.materiales[0].subtotal").value(org.hamcrest.Matchers.nullValue()))
            .andExpect(jsonPath("$.materiales[1].subtotal").value(10.0000))
            .andExpect(jsonPath("$.total").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test void listarDetalleAplicaPermisosAlTrabajo() throws Exception {
        consumo("PLA", BigDecimal.ONE, BigDecimal.ONE);
        String ruta = "/api/trabajos/" + trabajo.getId() + "/costos-materiales";
        mvc.perform(get(ruta).header("Authorization", token(operador))).andExpect(status().isOk());
        mvc.perform(get(ruta).header("Authorization", token(ajeno))).andExpect(status().isForbidden());
        mvc.perform(get(ruta).header("Authorization", token(cliente))).andExpect(status().isOk());
    }
}
