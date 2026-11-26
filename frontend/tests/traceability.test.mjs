import assert from 'node:assert/strict';
import test from 'node:test';

globalThis.sessionStorage = {
  getItem: () => null,
  setItem: () => {},
  removeItem: () => {},
};
globalThis.window = { dispatchEvent: () => {} };

const { consumptionResponsible, traceabilityApi } = await import('../src/modules/produccion/traceabilityService.js');

test('trazabilidad muestra el responsable real del backend', () => {
  const consumo = { usuarioId: 7, nombreUsuario: 'Ana Operadora', nombreInsumo: 'PLA' };
  assert.equal(consumptionResponsible(consumo), 'Ana Operadora');
});

test('trazabilidad usa datos demo únicamente cuando el endpoint no existe', async () => {
  let requestedUrl;
  globalThis.fetch = async url => {
    requestedUrl = url;
    return new Response(JSON.stringify({ mensaje: 'No existe' }), { status: 404, headers: { 'Content-Type': 'application/json' } });
  };

  const result = await traceabilityApi.consumos(42);

  assert.equal(result.simulated, true);
  assert.equal(Array.isArray(result.data), true);
  assert.match(requestedUrl, /\/api\/trabajos\/42\/consumos$/);
});

test('trazabilidad conserva los datos reales cuando el endpoint responde correctamente', async () => {
  const payload = [{ id: 9, insumo: 'PLA', cantidad: 25 }];
  globalThis.fetch = async () => new Response(JSON.stringify(payload), { status: 200, headers: { 'Content-Type': 'application/json' } });

  const result = await traceabilityApi.consumos(9);

  assert.equal(result.simulated, false);
  assert.deepEqual(result.data, payload);
});

test('trazabilidad propaga errores del servidor en lugar de usar datos demo', async () => {
  globalThis.fetch = async () => new Response(JSON.stringify({ mensaje: 'Error interno' }), { status: 500, headers: { 'Content-Type': 'application/json' } });

  await assert.rejects(traceabilityApi.historial(9), error => error.status === 500 && error.message === 'Error interno');
});
