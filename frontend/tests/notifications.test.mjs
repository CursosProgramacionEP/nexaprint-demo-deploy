import test from 'node:test';
import assert from 'node:assert/strict';
import { notificationItems, loadNotifications } from '../src/modules/cuenta/notificationService.js';

test('Administrador: alerta en el mínimo o por debajo, nunca stock normal', () => {
  const records = [{id:1,nombre:'Normal',stockActual:101,stockMinimo:100},
    {id:2,nombre:'En mínimo',stockActual:100,stockMinimo:100},
    {id:3,nombre:'Sin stock',stockActual:0,stockMinimo:100}];
  const items = notificationItems('ADMIN',records);
  assert.deepEqual(items.map(item=>item.id),[3,2]);
  assert.equal(items[0].state,'SIN_STOCK');
  assert.equal(items[1].state,'STOCK_BAJO');
});
test('Cliente: título de su trabajo y estado; operador: equipo y estado',()=>{
  assert.equal(notificationItems('CLIENTE',[{id:1,titulo:'Carcasa',estado:'EN_PROCESO'}])[0].detail,'Estado actual: En proceso');
  assert.equal(notificationItems('OPERADOR',[{id:1,nombre:'Ender',estado:'MANTENIMIENTO'}])[0].detail,'Estado actual: Mantenimiento');
  assert.deepEqual(notificationItems('DESCONOCIDO',[]),[]);
});
test('Cada rol consulta únicamente su recurso de notificaciones',async()=>{
  globalThis.sessionStorage={getItem:()=>null};
  const calls=[];const original=globalThis.fetch;
  try{
    globalThis.fetch=async url=>{calls.push(url);return new Response('[]',{status:200});};
    for(const rol of ['CLIENTE','OPERADOR','ADMIN']) await loadNotifications({id:1,rol});
    assert.deepEqual(calls,['/api/trabajos','/api/impresoras','/api/insumos']);
    await loadNotifications({id:1,rol:'DESCONOCIDO'});
    assert.equal(calls.length,3);
  }finally{globalThis.fetch=original;}
});
