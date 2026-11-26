import test from 'node:test';
import assert from 'node:assert/strict';
import { consumptionPayload, canRecordConsumption, canViewConsumptions } from '../src/modules/produccion/consumptionService.js';
const supplies = [{ id: 3, stockActual: 100 }];
const values = { insumoId: '3', cantidad: '100', motivo: '  Impresión de pieza  ' };
test('Se puede consumir exactamente el saldo y se conserva el motivo', () => {
  assert.deepEqual(consumptionPayload(values, supplies), { insumoId: 3, cantidad: '100', motivo: 'Impresión de pieza' });
});
test('Consumo fraccionado conserva la precisión ingresada', () => {
  assert.equal(consumptionPayload({ ...values, cantidad: '0.1234' }, supplies).cantidad, '0.1234');
});
for (const cantidad of ['0', '-1', '100.0001', 'NaN', 'Infinity', '0.00001']) {
  test(`No se descuenta una cantidad inválida: ${cantidad}`, () => assert.throws(() => consumptionPayload({ ...values, cantidad }, supplies)));
}
test('Sin material o sin justificación se rechaza el consumo', () => {
  assert.throws(() => consumptionPayload(values, []));
  assert.throws(() => consumptionPayload({ ...values, motivo: '   ' }, supplies));
  assert.throws(() => consumptionPayload({ ...values, motivo: 'x'.repeat(501) }, supplies));
});
test('Administrador y operador asignado registran durante producción o pausa', () => {
  const job = { operadorId: 2, estado: 'EN_PROCESO' };
  assert.equal(canRecordConsumption({ id: 1, rol: 'ADMIN' }, job), true);
  assert.equal(canRecordConsumption({ id: 2, rol: 'OPERADOR' }, job), true);
  assert.equal(canRecordConsumption({ id: 3, rol: 'OPERADOR' }, job), false);
  assert.equal(canViewConsumptions({ id: 2, rol: 'CLIENTE' }, job), false);
  assert.equal(canRecordConsumption({ rol: 'ADMIN' }, { ...job, estado: 'PAUSADO' }), true);
  assert.equal(canRecordConsumption({ rol: 'ADMIN' }, { ...job, estado: 'PENDIENTE' }), false);
  assert.equal(canRecordConsumption({ rol: 'ADMIN' }, { ...job, estado: 'TERMINADO' }), false);
});
