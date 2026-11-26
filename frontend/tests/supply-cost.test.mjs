import test from 'node:test';
import assert from 'node:assert/strict';
import { supplyPayload } from '../src/modules/inventario/inventoryService.js';
const supply = { nombre: 'PLA', stockActual: '100', stockMinimo: '10', capacidadMaxima: '1000' };
test('Un insumo sin precio conserva un costo desconocido, distinto de cero', () => {
  assert.equal(supplyPayload(supply).costoUnitario, null);
  assert.equal(supplyPayload({ ...supply, costoUnitario: '0' }).costoUnitario, '0');
});
test('El precio por unidad conserva sus cuatro decimales sin conversión binaria', () => {
  assert.equal(supplyPayload({ ...supply, costoUnitario: '0.1234' }).costoUnitario, '0.1234');
});
for (const costoUnitario of ['-1', 'NaN', 'Infinity', '0.00001', '1000000000000000']) {
  test(`No se registra un precio inválido: ${costoUnitario}`, () => {
    assert.throws(() => supplyPayload({ ...supply, costoUnitario }), /costo/);
  });
}
