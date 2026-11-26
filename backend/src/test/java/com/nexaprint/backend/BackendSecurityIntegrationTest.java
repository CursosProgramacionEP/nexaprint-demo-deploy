package com.nexaprint.backend;

import com.nexaprint.backend.entity.*;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.repository.*;

import com.nexaprint.backend.util.JwtUtil;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("postgres")
class BackendSecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired InsumoRepository insumos;
    @Autowired MovimientoInventarioRepository movimientos;
    @Autowired TrabajoRepository trabajos;
    @Autowired ArchivoDisenoRepository archivos;
    @Autowired ImpresoraRepository impresoras;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwt;
    Usuario admin, operador, cliente, otro;
    String a, o, c, x;

    @BeforeEach
    void preparar() {
        trabajos.deleteAll(); archivos.deleteAll(); movimientos.deleteAll();
        insumos.deleteAll(); impresoras.deleteAll(); usuarios.deleteAll();
        admin = usuario("admin@test.com", Rol.ADMIN);
        operador = usuario("operador@test.com", Rol.OPERADOR);
        cliente = usuario("cliente@test.com", Rol.CLIENTE);
        otro = usuario("otro@test.com", Rol.CLIENTE);
        a = token(admin); o = token(operador); c = token(cliente); x = token(otro);
    }

    Usuario usuario(String email, Rol rol) {
        return usuarios.save(Usuario.builder().nombreCompleto("Usuario prueba").email(email)
            .passwordHash(encoder.encode("Password2026!")).rol(rol).build());
    }
    String token(Usuario u) { return "Bearer " + jwt.generateToken(u.getEmail(), u.getRol().name()); }
    String body(MvcResult result) throws Exception { return result.getResponse().getContentAsString(); }
    long id(MvcResult result) throws Exception { return ((Number) JsonPath.read(body(result), "$.id")).longValue(); }
    ResultActions json(String method, String path, String auth, String data) throws Exception {
        var request = switch (method) {
            case "POST" -> post(path);
            case "PUT" -> put(path);
            case "DELETE" -> delete(path);
            default -> get(path);
        };
        if (auth != null) request.header("Authorization", auth);
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(data == null ? "" : data));
    }
    long insumo() throws Exception {
        return id(json("POST", "/api/insumos", a,
            "{\"nombre\":\"Resina\",\"categoria\":\"RESINA\",\"unidadMedida\":\"MILILITROS\",\"stockActual\":100,\"stockMinimo\":20,\"capacidadMaxima\":1000}")
            .andExpect(status().isCreated()).andReturn());
    }
    long impresora() throws Exception {
        return id(json("POST", "/api/impresoras", a,
            "{\"nombre\":\"Impresora A\",\"tipo\":\"FDM\",\"modelo\":\"Modelo 1\",\"descripcion\":\"Taller\"}")
            .andExpect(status().isCreated()).andReturn());
    }
    long trabajo(String auth) throws Exception {
        return id(json("POST", "/api/trabajos", auth, "{\"titulo\":\"Pieza de prueba\"}")
            .andExpect(status().isCreated()).andReturn());
    }
    long archivo(String auth) throws Exception {
        return id(mvc.perform(multipart("/api/archivos")
            .file(new MockMultipartFile("archivo", "pieza.stl", "application/octet-stream", "solid pieza".getBytes()))
            .param("tipo", "MODELO_3D").header("Authorization", auth))
            .andExpect(status().isCreated()).andReturn());
    }
    void asignar(long job, long machine) throws Exception {
        json("PUT", "/api/trabajos/" + job + "/operador", a, "{\"operadorId\":" + operador.getId() + "}").andExpect(status().isOk());
        json("PUT", "/api/trabajos/" + job + "/impresora", a, "{\"impresoraId\":" + machine + "}").andExpect(status().isOk());
    }
    void estado(long job, String auth, String data, int expected) throws Exception {
        json("PUT", "/api/trabajos/" + job + "/estado", auth, data).andExpect(status().is(expected));
    }

    @Test void anonymousAndInvalidJwtAreRejected() throws Exception {
        json("GET", "/api/insumos", null, null).andExpect(status().isUnauthorized());
        json("GET", "/api/insumos", "Bearer invalid", null).andExpect(status().isUnauthorized());
    }
    @Test void loginAndRegistrationUseRealCredentialsAndClientRole() throws Exception {
        json("POST", "/api/auth/login", null, "{\"email\":\"admin@test.com\",\"password\":\"Password2026!\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("ADMIN")).andExpect(jsonPath("$.token").isNotEmpty());
        json("POST", "/api/auth/login", null, "{\"email\":\"admin@test.com\",\"password\":\"incorrecta\"}")
            .andExpect(status().isUnauthorized());
        json("POST", "/api/auth/register", null, "{\"nombreCompleto\":\"Nuevo\",\"email\":\"nuevo@test.com\",\"password\":\"Password2026!\",\"rol\":\"ADMIN\"}")
            .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("CLIENTE"));
        assertTrue(encoder.matches("Password2026!", usuarios.findByEmail("nuevo@test.com").orElseThrow().getPasswordHash()));
    }
    @Test void clientCannotReadOrModifyInternalResources() throws Exception {
        long supply = insumo(), machine = impresora();
        for (String path : new String[]{"/api/insumos", "/api/insumos/alertas", "/api/insumos/movimientos", "/api/impresoras", "/api/usuarios"}) {
            json("GET", path, c, null).andExpect(status().isForbidden());
        }
        json("DELETE", "/api/insumos/" + supply, c, null).andExpect(status().isForbidden());
        json("PUT", "/api/insumos/" + supply, c, "{}").andExpect(status().isForbidden());
        json("POST", "/api/insumos/" + supply + "/movimientos", c, "{\"cantidad\":20,\"motivo\":\"Reposicion\"}").andExpect(status().isForbidden());
        json("DELETE", "/api/impresoras/" + machine, c, null).andExpect(status().isForbidden());
        assertTrue(insumos.existsById(supply));
    }
    @Test void operatorCannotManageUsersOrDeleteSupplies() throws Exception {
        long supply = insumo();
        json("GET", "/api/insumos", o, null).andExpect(status().isOk());
        json("GET", "/api/usuarios", o, null).andExpect(status().isForbidden());
        json("GET", "/api/usuarios/operadores", o, null).andExpect(status().isOk());
        json("DELETE", "/api/insumos/" + supply, o, null).andExpect(status().isForbidden());
        json("POST", "/api/insumos", o, "{}").andExpect(status().isForbidden());
    }
    @Test void movementsAreAtomicAndAudited() throws Exception {
        long supply = insumo();
        json("POST", "/api/insumos/" + supply + "/movimientos", o, "{\"cantidad\":20,\"motivo\":\"Compra\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.stockActual").value(120));
        json("POST", "/api/insumos/" + supply + "/movimientos", o, "{\"cantidad\":-100,\"motivo\":\"Salida\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.stockActual").value(20)).andExpect(jsonPath("$.estado").value("STOCK_BAJO"));
        json("POST", "/api/insumos/" + supply + "/movimientos", o, "{\"cantidad\":-21,\"motivo\":\"Salida excesiva\"}")
            .andExpect(status().isBadRequest());
        json("GET", "/api/insumos/" + supply + "/movimientos", a, null).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3)).andExpect(jsonPath("$[0].usuarioId").value(operador.getId()))
            .andExpect(jsonPath("$[0].stockAnterior").value(120)).andExpect(jsonPath("$[0].fecha").isNotEmpty());
        assertEquals(20, insumos.findById(supply).orElseThrow().getStockActual());
        json("DELETE", "/api/insumos/" + supply, a, null).andExpect(status().isNoContent());
        assertEquals(4, movimientos.findByInsumoIdOrderByFechaDescIdDesc(supply).size());
    }
    @Test void usersCanBeManagedOnlyByAdminAndDeactivationRevokesSession() throws Exception {
        String edit = "{\"nombreCompleto\":\"Cliente editado\",\"rol\":\"OPERADOR\",\"activo\":true}";
        json("PUT", "/api/usuarios/" + cliente.getId(), c, edit).andExpect(status().isForbidden());
        json("PUT", "/api/usuarios/" + cliente.getId(), a, edit).andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("OPERADOR"));
        json("GET", "/api/insumos", c, null).andExpect(status().isOk()); // Existing JWT follows new database role.
        json("DELETE", "/api/usuarios/" + cliente.getId(), a, null).andExpect(status().isNoContent());
        json("GET", "/api/usuarios/me", c, null).andExpect(status().isUnauthorized());
        json("POST", "/api/auth/login", null, "{\"email\":\"cliente@test.com\",\"password\":\"Password2026!\"}")
            .andExpect(status().isUnauthorized());
        assertTrue(usuarios.existsById(cliente.getId()));
    }
    @Test void adminCannotRemoveOwnAccess() throws Exception {
        json("DELETE", "/api/usuarios/" + admin.getId(), a, null).andExpect(status().isConflict());
        json("PUT", "/api/usuarios/" + admin.getId(), a, "{\"nombreCompleto\":\"Admin\",\"rol\":\"CLIENTE\",\"activo\":true}")
            .andExpect(status().isConflict());
    }
    @Test void jobListsAndDetailsAreScopedToOwnerOrAssignedOperator() throws Exception {
        long mine = trabajo(c), other = trabajo(x);
        json("GET", "/api/trabajos", c, null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(mine));
        json("GET", "/api/trabajos/" + other, c, null).andExpect(status().isForbidden());
        json("GET", "/api/trabajos?estado=PENDIENTE", c, null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        json("GET", "/api/trabajos", o, null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        json("GET", "/api/trabajos", a, null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        json("DELETE", "/api/trabajos/" + mine, c, null).andExpect(status().isForbidden());
    }
    @Test void clientsCannotClaimOtherCustomersOrFiles() throws Exception {
        long file = archivo(x);
        json("POST", "/api/trabajos", c, "{\"titulo\":\"Ajeno\",\"archivoId\":" + file + "}").andExpect(status().isForbidden());
        json("POST", "/api/trabajos", c, "{\"titulo\":\"Ajeno\",\"clienteId\":" + otro.getId() + "}").andExpect(status().isForbidden());
        json("POST", "/api/trabajos", a, "{\"titulo\":\"Por encargo\",\"clienteId\":" + otro.getId() + ",\"archivoId\":" + file + "}")
            .andExpect(status().isCreated()).andExpect(jsonPath("$.clienteId").value(otro.getId()));
    }
    @Test void fileAccessDownloadAndReviewRespectRoles() throws Exception {
        long file = archivo(c);
        json("GET", "/api/archivos", x, null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        json("GET", "/api/archivos/" + file, x, null).andExpect(status().isForbidden());
        json("GET", "/api/archivos/" + file + "/descarga", x, null).andExpect(status().isForbidden());
        json("GET", "/api/archivos/" + file + "/descarga", c, null).andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "application/octet-stream")).andExpect(content().string("solid pieza"));
        json("PUT", "/api/archivos/" + file + "/revision", c, "{\"estadoRevision\":\"APROBADO\",\"resultadoRevision\":\"Correcto\"}")
            .andExpect(status().isForbidden());
        json("PUT", "/api/archivos/" + file + "/revision", o, "{\"estadoRevision\":\"APROBADO\",\"resultadoRevision\":\"Correcto\"}")
            .andExpect(status().isOk());
        json("DELETE", "/api/archivos/" + file, x, null).andExpect(status().isForbidden());
        json("DELETE", "/api/archivos/" + file, o, null).andExpect(status().isForbidden());
        json("DELETE", "/api/archivos/" + file, c, null).andExpect(status().isNoContent());
    }
    @Test void invalidAndOversizedFilesAreRejected() throws Exception {
        for (String name : new String[]{"programa.exe", "../pieza.stl"}) {
            mvc.perform(multipart("/api/archivos").file(new MockMultipartFile("archivo", name, "application/octet-stream", new byte[]{1}))
                .param("tipo", "MODELO_3D").header("Authorization", c)).andExpect(status().isBadRequest());
        }
        mvc.perform(multipart("/api/archivos").file(new MockMultipartFile("archivo", "pieza.stl", "application/octet-stream", new byte[5 * 1024 * 1024 + 1]))
            .param("tipo", "MODELO_3D").header("Authorization", c)).andExpect(status().is(413));
    }
    @Test void assignedFilesCannotBeDeleted() throws Exception {
        long file = archivo(c);
        json("POST", "/api/trabajos", c, "{\"titulo\":\"Pieza\",\"archivoId\":" + file + "}").andExpect(status().isCreated());
        json("DELETE", "/api/archivos/" + file, a, null).andExpect(status().isConflict());
    }
    @Test void productionEnforcesAssignmentsTransitionsAndTimestamps() throws Exception {
        long job = trabajo(c), machine = impresora();
        estado(job, c, "{\"estado\":\"EN_PROCESO\"}", 403);
        estado(job, o, "{\"estado\":\"EN_PROCESO\"}", 403);
        estado(job, a, "{\"estado\":\"EN_PROCESO\"}", 409);
        json("PUT", "/api/trabajos/" + job + "/operador", a, "{\"operadorId\":" + cliente.getId() + "}").andExpect(status().isConflict());
        asignar(job, machine);
        estado(job, o, "{\"estado\":\"EN_PROCESO\"}", 200);
        var inicio = trabajos.findById(job).orElseThrow().getFechaHoraInicio();
        assertNotNull(inicio);
        estado(job, o, "{\"estado\":\"PENDIENTE\"}", 409);
        estado(job, o, "{\"estado\":\"PAUSADO\"}", 400);
        estado(job, o, "{\"estado\":\"PAUSADO\",\"causaFallo\":\"Falta de adhesion\"}", 200);
        estado(job, o, "{\"estado\":\"EN_PROCESO\"}", 200);
        assertEquals(inicio, trabajos.findById(job).orElseThrow().getFechaHoraInicio());
        estado(job, o, "{\"estado\":\"TERMINADO\"}", 200);
        assertNotNull(trabajos.findById(job).orElseThrow().getFechaHoraFin());
        assertEquals(EstadoImpresora.DISPONIBLE, impresoras.findById(machine).orElseThrow().getEstado());
        estado(job, a, "{\"estado\":\"EN_PROCESO\"}", 409);
    }
    @Test void busyAndMaintenancePrintersCannotBeReassigned() throws Exception {
        long first = trabajo(c), second = trabajo(x), machine = impresora();
        asignar(first, machine);
        json("PUT", "/api/trabajos/" + second + "/impresora", a, "{\"impresoraId\":" + machine + "}").andExpect(status().isConflict());
        json("PUT", "/api/impresoras/" + machine, a, "{\"nombre\":\"A\",\"tipo\":\"FDM\",\"estado\":\"DISPONIBLE\"}").andExpect(status().isConflict());
        json("DELETE", "/api/trabajos/" + first, a, null).andExpect(status().isNoContent());
        json("PUT", "/api/impresoras/" + machine, a, "{\"nombre\":\"A\",\"tipo\":\"FDM\",\"estado\":\"MANTENIMIENTO\"}").andExpect(status().isOk());
        json("PUT", "/api/trabajos/" + second + "/impresora", a, "{\"impresoraId\":" + machine + "}").andExpect(status().isConflict());
    }
    @Test void deletingFinishedJobDoesNotReleaseAnotherJobsPrinter() throws Exception {
        long first = trabajo(c), second = trabajo(x), machine = impresora();
        asignar(first, machine);
        estado(first, o, "{\"estado\":\"EN_PROCESO\"}", 200);
        estado(first, o, "{\"estado\":\"TERMINADO\"}", 200);
        asignar(second, machine);
        json("DELETE", "/api/trabajos/" + first, a, null).andExpect(status().isNoContent());
        assertEquals(EstadoImpresora.OCUPADA, impresoras.findById(machine).orElseThrow().getEstado());
    }
    @Test void assignedOperatorsCannotBeDeactivatedUntilJobsAreReassigned() throws Exception {
        long job = trabajo(c), machine = impresora(); asignar(job, machine);
        json("DELETE", "/api/usuarios/" + operador.getId(), a, null).andExpect(status().isConflict());
    }

    @Test void simultaneousWithdrawalsCannotLoseUpdatesOrOverdraw() throws Exception {
        long supply = insumo();
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var ready = new java.util.concurrent.CountDownLatch(2);
            var start = new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.Callable<Integer> withdraw = () -> {
                ready.countDown(); start.await();
                return json("POST", "/api/insumos/" + supply + "/movimientos", o,
                    "{\"cantidad\":-80,\"motivo\":\"Salida simultanea\"}").andReturn().getResponse().getStatus();
            };
            var one = pool.submit(withdraw); var two = pool.submit(withdraw);
            assertTrue(ready.await(5, java.util.concurrent.TimeUnit.SECONDS)); start.countDown();
            var results = new java.util.ArrayList<>(java.util.List.of(one.get(15, java.util.concurrent.TimeUnit.SECONDS),
                two.get(15, java.util.concurrent.TimeUnit.SECONDS)));
            results.sort(Integer::compareTo);
            assertEquals(java.util.List.of(200, 400), results);
            assertEquals(20, insumos.findById(supply).orElseThrow().getStockActual());
            assertEquals(2, movimientos.findByInsumoIdOrderByFechaDescIdDesc(supply).size());
        }
    }

    @Test void simultaneousAssignmentsReservePrinterOnlyOnce() throws Exception {
        long first = trabajo(c), second = trabajo(x), machine = impresora();
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var start = new java.util.concurrent.CountDownLatch(1);
            java.util.function.LongFunction<java.util.concurrent.Callable<Integer>> assign = job -> () -> {
                start.await();
                return json("PUT", "/api/trabajos/" + job + "/impresora", a,
                    "{\"impresoraId\":" + machine + "}").andReturn().getResponse().getStatus();
            };
            var one = pool.submit(assign.apply(first)); var two = pool.submit(assign.apply(second)); start.countDown();
            var results = new java.util.ArrayList<>(java.util.List.of(one.get(15, java.util.concurrent.TimeUnit.SECONDS),
                two.get(15, java.util.concurrent.TimeUnit.SECONDS)));
            results.sort(Integer::compareTo);
            assertEquals(java.util.List.of(200, 409), results);
        }
    }
}
