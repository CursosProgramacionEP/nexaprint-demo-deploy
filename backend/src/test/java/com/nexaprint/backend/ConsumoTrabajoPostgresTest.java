package com.nexaprint.backend;

import com.nexaprint.backend.dto.request.ConsumoTrabajoRequest;
import com.nexaprint.backend.entity.*;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.repository.*;
import com.nexaprint.backend.service.ConsumoTrabajoService;
import com.nexaprint.backend.util.JwtUtil;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Tag("postgres")
class ConsumoTrabajoPostgresTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired TrabajoRepository trabajos;
    @Autowired InsumoRepository insumos;
    @Autowired ConsumoTrabajoRepository consumos;
    @Autowired MovimientoInventarioRepository movimientos;
    @Autowired ConsumoTrabajoService service;
    @Autowired JwtUtil jwt;
    @Autowired JdbcTemplate jdbc;
    Usuario admin, operador, cliente, ajeno; Trabajo trabajo; Insumo insumo;
    @BeforeEach void preparar() {
        admin = usuario(Rol.ADMIN); operador = usuario(Rol.OPERADOR); cliente = usuario(Rol.CLIENTE); ajeno = usuario(Rol.OPERADOR);
        trabajo = trabajo();
        insumo = insumos.saveAndFlush(Insumo.builder().nombre("PLA " + UUID.randomUUID()).categoria(CategoriaInsumo.FILAMENTO)
            .unidadMedida(UnidadMedida.GRAMOS).stockActual(100d).stockMinimo(20d).capacidadMaxima(1000d)
            .costoUnitario(new BigDecimal("0.1234")).build());
    }
    @AfterEach void limpiar() {
        SecurityContextHolder.clearContext();
        // Solo filas creadas por esta prueba; no depende del orden de ejecución de otras suites.
        consumos.findAll().stream().filter(c -> c.getInsumoId().equals(insumo.getId())).forEach(consumos::delete);
        movimientos.findAll().stream().filter(m -> m.getInsumoId().equals(insumo.getId())).forEach(movimientos::delete);
        trabajos.findAll().stream().filter(t -> t.getCliente().getId().equals(cliente.getId())).forEach(trabajos::delete);
        insumos.deleteById(insumo.getId());
        for (var u : List.of(admin, operador, cliente, ajeno)) usuarios.deleteById(u.getId());
    }
    Usuario usuario(Rol rol) {
        return usuarios.saveAndFlush(Usuario.builder().nombreCompleto(rol.name()).email(UUID.randomUUID()+"@consumo.test")
            .passwordHash("solo-prueba").rol(rol).build());
    }
    Trabajo trabajo() {
        return trabajos.saveAndFlush(Trabajo.builder().titulo("Pieza " + UUID.randomUUID()).cliente(cliente)
            .operador(operador).estado(EstadoTrabajo.EN_PROCESO).build());
    }
    String token(Usuario usuario) { return "Bearer " + jwt.generateToken(usuario.getEmail(), usuario.getRol().name()); }
    String ruta() { return "/api/trabajos/"+trabajo.getId()+"/consumos"; }
    String datos(String cantidad) { return "{\"insumoId\":"+insumo.getId()+",\"cantidad\":"+cantidad+",\"motivo\":\"Pieza impresa\"}"; }
    void consumir(Usuario u, String cantidad, int estado) throws Exception {
        mvc.perform(post(ruta()).header("Authorization",token(u)).contentType(MediaType.APPLICATION_JSON).content(datos(cantidad)))
            .andExpect(status().is(estado));
    }
    @Test void registrarUnaSalidaConservaSaldoResponsableYPrecioHistorico() throws Exception {
        consumir(admin, "80", 201);
        assertEquals(20d, insumos.findById(insumo.getId()).orElseThrow().getStockActual());
        assertEquals(EstadoInsumo.STOCK_BAJO, insumos.findById(insumo.getId()).orElseThrow().getEstado());
        var c = consumos.findByTrabajoIdOrderByFechaDescIdDesc(trabajo.getId()).getFirst();
        var m = movimientos.findById(c.getMovimientoId()).orElseThrow();
        assertEquals(-80d,m.getCantidad()); assertEquals(100d,m.getStockAnterior()); assertEquals(20d,m.getStockPosterior());
        assertEquals(trabajo.getId(),m.getTrabajoId()); assertEquals(admin.getId(),c.getUsuarioId());
        assertEquals(c.getFecha(),m.getFecha()); assertEquals(0,new BigDecimal("0.1234").compareTo(c.getCostoUnitario()));
        var actualizado = insumos.findById(insumo.getId()).orElseThrow();
        actualizado.setNombre("Nuevo nombre"); actualizado.setCostoUnitario(BigDecimal.TEN); insumos.saveAndFlush(actualizado);
        mvc.perform(get(ruta()).header("Authorization",token(admin)))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].nombreInsumo").value(insumo.getNombre()))
            .andExpect(jsonPath("$[0].costoUnitario").value(0.1234));
    }
    @Test void saldoExactoAgotadoYFaltaDeStockNoGeneraUnSegundoMovimiento() throws Exception {
        consumir(admin, "100", 201); consumir(admin, "0.0001", 409);
        assertEquals(0d,insumos.findById(insumo.getId()).orElseThrow().getStockActual());
        assertEquals(1,consumos.findByTrabajoIdOrderByFechaDescIdDesc(trabajo.getId()).size());
    }
    @Test void rechazaCantidadesNoPositivasYMotivosVaciosSinTocarStock() throws Exception {
        for (String n : List.of("0", "-1", "null", "0.00001")) consumir(admin,n,400);
        mvc.perform(post(ruta()).header("Authorization",token(admin)).contentType(MediaType.APPLICATION_JSON)
            .content(datos("5").replace("Pieza impresa","   "))).andExpect(status().isBadRequest());
        assertEquals(100d,insumos.findById(insumo.getId()).orElseThrow().getStockActual());
        assertTrue(consumos.findByTrabajoIdOrderByFechaDescIdDesc(trabajo.getId()).isEmpty());
    }
    @Test void operadorAsignadoRegistraYOperadorAjenoRecibe403() throws Exception {
        consumir(operador,"5",201);
        consumir(ajeno,"5",403);
        mvc.perform(get(ruta()).header("Authorization",token(ajeno))).andExpect(status().isForbidden());
        mvc.perform(get(ruta()).header("Authorization",token(operador))).andExpect(status().isOk());
    }
    @Test void clienteNoRegistraYAnonimoNoAccede() throws Exception {
        consumir(cliente,"5",403);
        mvc.perform(get(ruta()).header("Authorization",token(cliente))).andExpect(status().isOk());
        mvc.perform(post(ruta()).contentType(MediaType.APPLICATION_JSON).content(datos("5"))).andExpect(status().isUnauthorized());
    }
    @Test void sinPrecioElConsumoConservaCostoDesconocido() throws Exception {
        insumo.setCostoUnitario(null); insumos.saveAndFlush(insumo); consumir(admin,"5",201);
        assertNull(consumos.findByTrabajoIdOrderByFechaDescIdDesc(trabajo.getId()).getFirst().getCostoUnitario());
    }
    @Test void pausadoAdmiteMaterialYTerminadoOPendienteNoAdmitenCambios() throws Exception {
        trabajo.setEstado(EstadoTrabajo.PAUSADO); trabajos.saveAndFlush(trabajo); consumir(admin,"5",201);
        for (var estado : List.of(EstadoTrabajo.TERMINADO,EstadoTrabajo.PENDIENTE)) {
            trabajo.setEstado(estado); trabajos.saveAndFlush(trabajo); consumir(admin,"5",409);
        }
        assertEquals(95d,insumos.findById(insumo.getId()).orElseThrow().getStockActual());
    }
    @Test void unFalloAlPersistirElConsumoRevierteTambienStockYMovimiento() {
        String restriccion = "fallo_consumo_"+insumo.getId();
        jdbc.execute("alter table consumos_trabajo add constraint "+restriccion+" check (insumo_id <> "+insumo.getId()+")");
        try {
            autenticar(admin);
            assertThrows(org.springframework.dao.DataIntegrityViolationException.class, () ->
                service.registrar(trabajo.getId(), new ConsumoTrabajoRequest(insumo.getId(),BigDecimal.TEN,"Pieza impresa")));
        } finally { jdbc.execute("alter table consumos_trabajo drop constraint "+restriccion); }
        assertEquals(100d,insumos.findById(insumo.getId()).orElseThrow().getStockActual());
        assertTrue(movimientos.findByInsumoIdOrderByFechaDescIdDesc(insumo.getId()).isEmpty());
        assertTrue(consumos.findByTrabajoIdOrderByFechaDescIdDesc(trabajo.getId()).isEmpty());
    }
    @Test void dosTrabajosConcurrentesNoPuedenGastarElMismoSaldo() throws Exception {
        Trabajo segundo = trabajo(); var inicio = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var resultados = new ArrayList<Future<Boolean>>();
            for (Long id : List.of(trabajo.getId(),segundo.getId())) resultados.add(pool.submit(() -> {
                try { inicio.await(); autenticar(admin); service.registrar(id,
                    new ConsumoTrabajoRequest(insumo.getId(),new BigDecimal("80"),"Pieza impresa")); return true;
                } catch (com.nexaprint.backend.exception.ConflictoException e) { return false; }
                finally { SecurityContextHolder.clearContext(); }
            }));
            inicio.countDown(); int aceptados=0;
            for (var r : resultados) if(r.get(15,TimeUnit.SECONDS)) aceptados++;
            assertEquals(1,aceptados);
        }
        assertEquals(20d,insumos.findById(insumo.getId()).orElseThrow().getStockActual());
        assertEquals(1,movimientos.findByInsumoIdOrderByFechaDescIdDesc(insumo.getId()).size());
    }
    void autenticar(Usuario u) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(u.getEmail(),null,List.of()));
    }

    @Test void fraccionesDecimalesNoDejanUnSaldoResidualAlAgotarse() throws Exception {
        insumo.setStockActual(0.3d); insumos.saveAndFlush(insumo);
        consumir(admin,"0.1",201); consumir(admin,"0.2",201);
        var actualizado = insumos.findById(insumo.getId()).orElseThrow();
        assertEquals(0d,actualizado.getStockActual()); assertEquals(EstadoInsumo.SIN_STOCK,actualizado.getEstado());
    }
    @Test void eliminarUnMaterialNoBorraLosConsumosNiSuNombreHistorico() throws Exception {
        consumir(admin,"5",201);
        mvc.perform(delete("/api/insumos/"+insumo.getId()).header("Authorization",token(admin))).andExpect(status().isNoContent());
        mvc.perform(get(ruta()).header("Authorization",token(operador)))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].nombreInsumo").value(insumo.getNombre()));
        assertFalse(insumos.existsById(insumo.getId()));
    }
    @Test void recursosInexistentesNoGeneranMovimientos() throws Exception {
        mvc.perform(post(ruta()).header("Authorization",token(admin)).contentType(MediaType.APPLICATION_JSON)
            .content(datos("5").replace("\"insumoId\":"+insumo.getId(),"\"insumoId\":9223372036854775807")))
            .andExpect(status().isNotFound());
        mvc.perform(get("/api/trabajos/9223372036854775807/consumos").header("Authorization",token(admin)))
            .andExpect(status().isNotFound());
        assertTrue(consumos.findByTrabajoIdOrderByFechaDescIdDesc(trabajo.getId()).isEmpty());
    }
}
