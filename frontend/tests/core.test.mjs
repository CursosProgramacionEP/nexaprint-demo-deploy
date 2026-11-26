import test from 'node:test';
import assert from 'node:assert/strict';
import { canManage, isStaff, canRequestJob, canDeleteFile, canOperateJob, nextJobStates } from '../src/shared/permissions.js';
import { supplyPayload } from '../src/modules/inventario/inventoryService.js';
import { validateFile, FILE_LIMIT } from '../src/modules/archivos/fileService.js';
import { request, session, SESSION_EXPIRED } from '../src/shared/api.js';

test('Permisos: cliente, operador asignado y administrador', () => {
  const admin={id:1,rol:'ADMIN'}, operator={id:2,rol:'OPERADOR'}, client={id:3,rol:'CLIENTE'};
  assert.ok(canManage(admin)); assert.ok(!canManage(client)); assert.ok(!isStaff(client));
  assert.ok(isStaff(operator)); assert.ok(!canRequestJob(operator)); assert.ok(canRequestJob(client));
  assert.ok(canDeleteFile(client,{usuarioId:3})); assert.ok(!canDeleteFile(client,{usuarioId:4}));
  assert.ok(canOperateJob(operator,{operadorId:2})); assert.ok(!canOperateJob(operator,{operadorId:4}));
  assert.ok(!canOperateJob(client,{operadorId:3})); assert.ok(canOperateJob(admin,{}));
});
test('Estados permitidos y trabajo terminado sin reapertura',()=>{
  assert.deepEqual(nextJobStates({estado:'PENDIENTE'}),['EN_PROCESO']);
  assert.deepEqual(nextJobStates({estado:'EN_PROCESO'}),['PAUSADO','TERMINADO']);
  assert.deepEqual(nextJobStates({estado:'PAUSADO'}),['EN_PROCESO']);
  assert.deepEqual(nextJobStates({estado:'TERMINADO'}),[]);
});
test('Inventario: conversión y límites',()=>{
  const base={nombre:' PLA ',categoria:'FILAMENTO',unidadMedida:'GRAMOS',stockActual:'10.5',stockMinimo:'2',capacidadMaxima:'20'};
  assert.equal(supplyPayload(base).stockActual,10.5); assert.equal(supplyPayload(base).nombre,'PLA');
  for(const stockActual of ['-1','NaN','21']) assert.throws(()=>supplyPayload({...base,stockActual}));
  assert.throws(()=>supplyPayload({...base,stockMinimo:'21'}));
});
test('Archivos: tipo, tamaño, vacío y extensión en mayúsculas',()=>{
  validateFile({name:'pieza.STL',size:FILE_LIMIT},'MODELO_3D');
  validateFile({name:'control.ino',size:10},'CODIGO');
  for(const file of [{name:'x.exe',size:10},{name:'x.stl',size:0},{name:'x.stl',size:FILE_LIMIT+1}])
    assert.throws(()=>validateFile(file,'MODELO_3D'));
  assert.throws(()=>validateFile({name:'pieza.stl',size:10},'CODIGO'));
});
test('API: token real, errores, multipart y cierre de sesión',async()=>{
  const values=new Map(); globalThis.sessionStorage={getItem:k=>values.get(k),setItem:(k,v)=>values.set(k,v),removeItem:k=>values.delete(k)};
  const events=[];globalThis.window={dispatchEvent:e=>events.push(e.type)};
  const original=globalThis.fetch;let captured;
  try {
    session.set('token-prueba');
    globalThis.fetch=async(url,options)=>{captured={url,...options};return new Response(JSON.stringify({id:1}),{status:200});};
    await request('/trabajos',{method:'POST',body:{titulo:'Pieza'}});
    assert.equal(captured.url,'/api/trabajos'); assert.equal(captured.headers.get('Authorization'),'Bearer token-prueba');
    assert.equal(captured.body,'{"titulo":"Pieza"}');
    await request('/auth/login',{publicRequest:true,body:{email:'x'},method:'POST'});
    assert.equal(captured.headers.get('Authorization'),null);
    const form=new FormData();form.append('tipo','MODELO_3D'); await request('/archivos',{body:form,method:'POST'});
    assert.equal(captured.body,form);assert.equal(captured.headers.get('Content-Type'),null);
    globalThis.fetch=async()=>new Response(JSON.stringify({mensaje:'Stock insuficiente'}),{status:409});
    await assert.rejects(request('/insumos'),{message:'Stock insuficiente',status:409});assert.equal(session.get(),'token-prueba');
    globalThis.fetch=async()=>new Response('{}',{status:401});
    await assert.rejects(request('/usuarios/me'),{status:401});assert.equal(session.get(),undefined);assert.deepEqual(events,[SESSION_EXPIRED]);
    globalThis.fetch=async()=>new Response(null,{status:204});assert.equal(await request('/archivos/1',{method:'DELETE'}),null);
    globalThis.fetch=async()=>{throw new TypeError('offline')};await assert.rejects(request('/trabajos'),/conectar con el servidor/);
  } finally {globalThis.fetch=original;}
});
