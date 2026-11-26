# Consumo de insumos por trabajo (RF06)

El administrador y el operador asignado registran los materiales realmente usados desde **Producción → Detalle → Insumos consumidos**. Se admiten trabajos `EN_PROCESO` y `PAUSADO`; un trabajo pendiente todavía no consume material y uno terminado conserva su historial sin nuevas salidas.

## Contrato para integrar los otros trabajos del módulo 5

- `POST /api/trabajos/{trabajoId}/consumos`: crea un consumo, responde `201`.
- `GET /api/trabajos/{trabajoId}/consumos`: lista del más reciente al más antiguo, responde `200` (lista vacía si aún no hay consumos).
- Ambos requieren JWT de administrador o del operador asignado. Un cliente y un operador ajeno reciben `403`; sin sesión, `401`.

Ejemplo de solicitud:

```json
{"insumoId": 12, "cantidad": "25.5000", "motivo": "Material utilizado para imprimir la carcasa"}
```

La cantidad es positiva, admite doce enteros y cuatro decimales y usa la unidad del catálogo (`GRAMOS`, `MILILITROS`, etc.). El motivo es obligatorio y admite 500 caracteres. El servidor responde `400` a datos inválidos, `404` a recursos inexistentes y `409` a stock insuficiente o estado incompatible.

La respuesta incluye `id`, `trabajoId`, `insumoId`, `nombreInsumo`, `unidadMedida`, `cantidad`, `costoUnitario`, `movimientoId`, `usuarioId`, `nombreUsuario`, `motivo` y `fecha`. Usuario y fecha se obtienen del servidor, no del formulario.

## Stock y trazabilidad

Una transacción bloquea primero el trabajo y luego el insumo. Dentro de ella se descuenta el stock, se recalcula la alerta, se genera una `SALIDA` de inventario con `trabajoId` y se guarda el consumo asociado a `movimientoId`. Un fallo revierte los tres cambios. Dos trabajos que compiten por el mismo insumo no pueden gastar el mismo saldo.

Los nombres, unidad y costo se copian al consumo. Editar o dar de baja el insumo no modifica esas copias históricas. No se ofrecen operaciones de edición ni eliminación de consumos. Los identificadores históricos no tienen eliminación en cascada. Si se elimina un trabajo, la evidencia permanece en persistencia y en movimientos; la ruta del trabajo eliminado devuelve `404`.

## Costos para la rama de Rodrigo

`Insumo.costoUnitario` representa **soles por una unidad de medida del inventario**, con cuatro decimales. Ejemplo: un rollo de 1000 gramos adquirido a S/ 80 equivale a S/ 0.0800 por gramo.

El costo es opcional. `null` significa **no informado**, distinto de `0`. Los insumos existentes mantienen `null` al incorporar la columna; no se inventan precios para datos anteriores. El formulario de inventario permite informarlo o dejarlo vacío. En `PUT /api/insumos/{id}` el formulario completo envía el costo; omitirlo o enviarlo como `null` lo deja sin informar.

`ConsumoTrabajo.costoUnitario` es la copia del precio al consumir. Para calcular materiales debe multiplicarse esa copia por `cantidad` usando `BigDecimal`, sin consultar el precio actual del catálogo. Si falta un precio, el total es incompleto. El cálculo agregado y la interfaz general de trazabilidad corresponden a las otras ramas.

## Persistencia y pruebas

Se añade `consumos_trabajo`, la columna nullable `insumos.costo_unitario` y `movimientos_inventario.trabajo_id`. El proyecto utiliza `spring.jpa.hibernate.ddl-auto=update` para desarrollo; Hibernate añade la estructura al iniciar. La base de pruebas es descartable y utiliza `create-drop`.

```bash
cd frontend
npm test
npm run build
cd ../backend
./mvnw test
./mvnw -Ppostgres-it test
```

En Windows se utiliza `mvnw.cmd`. Configura `TEST_DB_URL`, `TEST_DB_USERNAME` y `TEST_DB_PASSWORD` para una base PostgreSQL exclusiva de pruebas. Consulta [Pruebas y CI](pruebas-ci.md).

Las pruebas cubren límites de cantidad y precio, permisos, estados, saldo exacto y fraccionado, costo desconocido, cambios posteriores del catálogo, baja de materiales, recursos inexistentes, reversión ante fallo de persistencia y consumos concurrentes. La configuración actual de Actions se ejecuta al abrir un PR hacia `main` y en los push a `main`; un push a esta rama por sí solo no dispara ese flujo.

El formulario bloquea envíos mientras espera la respuesta. La API no implementa claves de idempotencia: si una respuesta se pierde, consulta el historial antes de repetir el registro.
