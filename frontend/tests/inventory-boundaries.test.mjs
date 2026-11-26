import test from 'node:test';
import assert from 'node:assert/strict';
import { supplyPayload } from '../src/modules/inventario/inventoryService.js';

const insumo = {
  nombre: 'Resina', categoria: 'RESINA', unidadMedida: 'MILILITROS',
  stockActual: '10', stockMinimo: '20', capacidadMaxima: '100',
};

for (const [caso, stockActual, stockMinimo, capacidadMaxima] of [
  ['almacen vacio y capacidad cero', '0', '0', '0'],
  ['stock exactamente en la capacidad', '100', '20', '100'],
  ['stock exactamente en el minimo', '20', '20', '100'],
  ['stock bajo que requiere reposicion', '10', '100', '100'],
]) {
  test(`Inventario: acepta ${caso}`, () => {
    const resultado = supplyPayload({ ...insumo, stockActual, stockMinimo, capacidadMaxima });
    assert.equal(resultado.stockActual, Number(stockActual));
    assert.equal(resultado.stockMinimo, Number(stockMinimo));
    assert.equal(resultado.capacidadMaxima, Number(capacidadMaxima));
  });
}

for (const [campo, valor] of [
  ['stockActual', 'Infinity'],
  ['stockMinimo', 'Infinity'],
  ['capacidadMaxima', 'Infinity'],
  ['capacidadMaxima', '-1'],
]) {
  test(`Inventario: rechaza ${campo} con valor ${valor}`, () => {
    assert.throws(() => supplyPayload({ ...insumo, [campo]: valor }), /mayores o iguales a cero/);
  });
}
