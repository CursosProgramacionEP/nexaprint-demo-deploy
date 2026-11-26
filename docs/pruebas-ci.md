# Pruebas e integración continua de NexaPrint

El workflow está en `.github/workflows/ic.yml`. Las pruebas viven en el código del proyecto y se pueden ejecutar antes de hacer commit.

## Cuándo se ejecuta

- `push` a `main`.
- `pull_request` dirigido a `main`: apertura, nuevos commits y reapertura.
- Un push a `dev/<rama-personal>` sin un PR abierto hacia `main` no inicia este workflow. Con un PR abierto hacia `main`, sus nuevos commits vuelven a ejecutar las comprobaciones.

Los tres jobs no tienen `needs`, por lo que GitHub puede ejecutarlos en paralelo. Un fallo en cualquiera hace fallar la comprobación correspondiente. No se permiten errores mediante `continue-on-error` ni se omiten suites vacías.

| Job | Comando | Dependencias |
| --- | --- | --- |
| Frontend | `npm ci`, `npm test`, `npm run build` | Node 24 |
| Java unitarias | `mvn --batch-mode test` | Java 21 y Maven; sin base de datos |
| Java PostgreSQL | `mvn --batch-mode -Ppostgres-it test` | Java 21, Maven y PostgreSQL 18 |

## Qué reglas se comprueban

| Suite | Ejemplos de comportamiento esperado | ¿PostgreSQL? |
| --- | --- | --- |
| Frontend: core, notificaciones y límites de inventario | Permisos por rol, estados de producción, carga hasta 5 MB, límites de stock, avisos de reposición y sesión vencida | No |
| `InsumoEstadoTest` | Stock cero: sin stock. Stock igual al mínimo: alerta. Stock por encima del mínimo: disponible | No |
| `InsumoServiceNegocioTest` | Una salida no puede dejar saldo negativo. Una entrada no puede superar la capacidad. Los movimientos válidos generan trazabilidad | No; repositorios y registro de movimientos simulados |
| `TrabajoServiceNegocioTest` | No iniciar sin impresora y operador activo, no saltar etapas, exigir motivo de pausa, conservar el inicio al reanudar y liberar la impresora al terminar | No; dependencias simuladas |
| Recuperación: correo y límite de solicitudes | Mensaje de recuperación correcto y bloqueo al exceder solicitudes | No; no se envía correo real |
| `BackendApplicationTests` | La conexión usada por las suites de persistencia es PostgreSQL real | Sí |
| `RegistroUsuarioPostgresTest` | Rechazar un correo ya registrado por la API, conservar la cuenta original y comprobar la restricción única de la base de datos | Sí |
| `BackendSecurityIntegrationTest` | Acceso de clientes, permisos de operadores, inventario e historial persistidos, ciclo de producción y competencia simultánea por stock o impresoras | Sí |
| `PasswordRecoveryIntegrationTest` | Tokens de un solo uso, vencimiento y cambio de contraseña con persistencia | Sí; transporte de correo simulado |

Las pruebas sin base de datos evalúan reglas del negocio con entradas y resultados esperados. Las de integración comprueban además API, transacciones, restricciones y bloqueos con los repositorios reales. No se sustituye PostgreSQL por H2.

## Ejecutar antes del commit

Desde `frontend/`:

```bash
npm ci
npm test
npm run build
```

Desde `backend/`, sin levantar ninguna base:

```bash
mvn --batch-mode test
```

Maven excluye por defecto las clases con `@Tag("postgres")`. El perfil `postgres-it` selecciona exclusivamente esas clases.

Para integración, crear un PostgreSQL descartable. Por ejemplo:

```bash
docker run --name nexaprint-test -d -p 55432:5432 -e POSTGRES_DB=nexaprint_test -e POSTGRES_USER=nexaprint_ci -e POSTGRES_PASSWORD=nexaprint_ci_test postgres:18
docker exec nexaprint-test pg_isready -U nexaprint_ci -d nexaprint_test
```

Esperar a que `pg_isready` confirme que acepta conexiones y ejecutar desde `backend/`:

PowerShell:

```powershell
$env:TEST_DB_URL = 'jdbc:postgresql://localhost:55432/nexaprint_test'
$env:TEST_DB_USERNAME = 'nexaprint_ci'
$env:TEST_DB_PASSWORD = 'nexaprint_ci_test'
mvn --batch-mode -Ppostgres-it test
```

Bash:

```bash
TEST_DB_URL=jdbc:postgresql://localhost:55432/nexaprint_test TEST_DB_USERNAME=nexaprint_ci TEST_DB_PASSWORD=nexaprint_ci_test mvn --batch-mode -Ppostgres-it test
```

**Usar únicamente una base descartable:** el perfil Spring `test` utiliza `create-drop` y las suites eliminan datos entre casos. Nunca apuntar `TEST_DB_URL` a desarrollo compartido o producción. En Actions la base se crea dentro del job y se descarta al terminar, sin credenciales reales ni secretos del proyecto.

Para retirar el contenedor de prueba creado con el ejemplo:

```bash
docker rm -f nexaprint-test
```

Los informes Java quedan en `backend/target/surefire-reports/`. Actions los conserva durante siete días, incluso cuando falla una prueba.

## Alcance

Las pruebas de navegador `test:browser` y los scripts `*.browser.cjs` existentes requieren un navegador y servidores iniciados. Esta configuración ejecuta las pruebas de Node independientes y compila el frontend; no presenta esos scripts de navegador como pruebas ejecutadas en CI.

El servicio de IA permanece como un esqueleto y no se llama a proveedores externos en estas suites. Este cambio no configura políticas de merge, protección de ramas ni reglas de aprobación.
